# Architecture & Design Decisions

## Decision Points (D1–D6)

### D1. Server Time Synchronization & Offline Continuity
Whenever the app receives a response from the fake API (`getCatalog()` or `postOrder()`), it records a clock anchor pair `(serverEpochMs, elapsedRealtimeMs)` (plus a persisted wall-clock fallback for reboot detection) in local storage (Room `ServerClockEntity` / `SharedPreferences`). While offline, current server time is computed as `anchorServerEpochMs + (currentElapsedRealtimeMs - anchorElapsedRealtimeMs)`, which uses Android's monotonic `SystemClock.elapsedRealtime()` so manual changes to the phone's wall clock have zero effect. On an app restart within the same boot session, the persisted `(serverEpochMs, elapsedRealtimeMs)` anchor restores exact server time immediately without needing network access.

### D2. Order States, Transitions, and Cashier Visibility
Orders move through a strict local lifecycle: `DRAFT` (in-memory/SavedStateHandle while building cart) → `PENDING_PAYMENT` (persisted in Room before invoking a card charge so the `clientOrderId` and `cardRef` survive rotation/process death) → `PENDING_SYNC` (once full payable is covered, saved atomically with lines and payments; cashier immediately sees "Done" and the local receipt number `T1-yyyyMMdd-0001`). In the background, WorkManager transitions `PENDING_SYNC` → `SYNCING` → `SYNCED` (showing the server order number) or back to `PENDING_SYNC` with incremented `syncAttempts` on transient failure. After 5 failed attempts, the order transitions to `FAILED`, remains permanently visible in the Orders list with its error reason, and exposes a manual **Retry** button that resets `syncAttempts` to 0 and moves it back to `PENDING_SYNC`.

### D3. Lifecycle of `clientOrderId` and `cardRef`
Both `clientOrderId` (UUID) and the card payment's `cardRef` (UUID) are generated and persisted to Room inside a `PENDING_PAYMENT` order/payment intent record **before** calling `LegacyCardTerminal.charge()`. This guarantees that if the screen rotates or the Android process is killed while waiting for the terminal callback, the app recovers the exact `cardRef` from Room on relaunch and calls `queryStatus(cardRef)` instead of generating a new ref or calling `charge()` a second time. Once the payment is approved (or split cash+card is fully settled), the same `clientOrderId` is finalized to `PENDING_SYNC` in a single Room transaction.

### D4. Split Payment Order & Decline Handling
In a split payment, the **card tender is always processed first**, before collecting cash from the customer. If the card is declined (e.g., `INSUFFICIENT_FUNDS`), no cash has changed hands yet, the order remains unpaid (`PENDING_PAYMENT`), and the cashier can immediately switch to another tender (full cash or a different card attempt with a new `cardRef`) without having to refund physical cash. Only after the card portion is `APPROVED` (and persisted) does the cashier enter the cash tendered for the remaining balance and see the change due.

### D5. Catalog Version Drift for Unsynced Orders
Unsynced orders always preserve and send the **exact prices, line totals, discounts, VAT, and catalog version captured at the time of sale**, and the printed receipt always reflects those snapshotted amounts. Changing the catalog on the server (e.g., bumping Latte base from 220 to 240 in version 2) only affects new orders created after the new catalog is fetched; it never retroactively recalculates already-paid unsynced orders, because the customer already paid and received a receipt for the original amount.

### D6. Room Schema & Sync JSON Shapes
Room uses normalized tables with foreign keys and atomic `@Transaction` writes:
- `orders` (`clientOrderId` PK, `receiptNo` UNIQUE, `serverOrderNo`, `businessDate` `yyyy-MM-dd`, `serverTimestampMs`, `catalogVersion`, `couponCode`, `subtotalPoisha`, `p1DiscountPoisha`, `p2DiscountPoisha`, `orderDiscountType`, `orderDiscountPoisha`, `vatPoisha`, `payablePoisha`, `status`, `syncAttempts`, `lastError`, `createdAtSeq`)
- `order_lines` (`id` PK, `orderId` FK, `productId`, `productName`, `category`, `sizeId`, `sizeName`, `modifiersJson`, `unitPricePoisha`, `quantity`, `lineTotalPoisha`)
- `payments` (`id` PK, `orderId` FK, `method` `CASH`/`CARD`, `amountPoisha`, `tenderedPoisha`, `changePoisha`, `cardRef` UNIQUE nullable, `authCode`, `status` `PENDING`/`APPROVED`/`DECLINED`)
- `receipt_sequences` (`businessDate` PK, `lastSeq`) and `server_clock_anchor` (`id` PK, `serverEpochMs`, `elapsedRealtimeMs`)

The `postOrder` payload serializes `OrderSyncDto` with `clientOrderId`, `receiptNo`, `catalogVersion`, `serverTimestampMs`, `couponCode`, `lines[]` (each with `productId`, `sizeId`, `modifiers[]`, `unitPricePoisha`, `quantity`, `lineTotalPoisha`), `pricing` (`p1`, `p2`, `subtotal`, `orderDiscount`, `vat`, `payable` in poisha), and `payments[]` (`method`, `amountPoisha`, `cardRef`, `authCode`).

---

## Checkpoints (C1–C4)

### C1. Why `Double` Is Risky for Money & Hand Rounding of VAT `47.025 BDT`
IEEE-754 binary floating-point (`Double`) cannot represent most base-10 fractions (like `0.01` or `0.10`) exactly; repeated additions, multiplications, and percentage calculations accumulate binary representation drift (e.g., `1094.31` is actually stored as `1094.30999999999994543...`), which can push boundary values like `.005` or `.50` onto the wrong side of a rounding threshold and cause penny/poisha mismatches across receipts and accounting totals. Keeping all monetary amounts as exact integer `Long` poisha (`1 BDT = 100 poisha`) eliminates representation error completely.

**Hand rounding of VAT `47.025 BDT`:**
- `47.025 BDT = 4,702.5 poisha` (arising from `5%` of `940.50 BDT` = `94,050 poisha`: `94,050 × 5 / 100 = 4,702.5`).
- Under **round half-up** to the nearest poisha, a fractional part of exactly `.5` rounds **up** away from zero: `4,702.5 poisha → 4,703 poisha = 47.03 BDT`.
- Using exact integer math: `(94,050 × 5 + 50) / 100 = 470,300 / 100 = 4,703 poisha` (`47.03 BDT`).

### C2. Card Terminal Wrapper Callback Scenarios
The suspend wrapper uses `suspendCancellableCoroutine` guarded by an `AtomicBoolean(false)` (`completed`) and a `withTimeoutOrNull(15_000L)`:
- **(a) Callback arrives once:** The first callback atomically flips `completed` from `false` to `true` and resumes the coroutine with `CardResult.Approved(authCode)` or `CardResult.Declined(reason)`.
- **(b) Callback arrives twice:** The first callback flips `completed` to `true` and resumes the coroutine; the second callback sees `compareAndSet(false, true) == false` and is safely ignored, so no `IllegalStateException` is thrown and no duplicate payment is recorded.
- **(c) Callback never arrives:** After 15 seconds, `withTimeoutOrNull` returns `null` (cancelling the waiting coroutine). The wrapper immediately calls `terminal.queryStatus(ref)` (never `charge()`): `"APPROVED"` returns `CardResult.Approved(...)`, `"DECLINED"` returns `CardResult.Declined(...)`, and `"NOT_FOUND"` returns `CardResult.Unknown`.
- **(d) Callback arrives after the coroutine was cancelled:** Because `completed` is set to `true` in `invokeOnCancellation` (and `cont.isActive` is checked), the late callback is a no-op and never crashes the background executor thread. Meanwhile, because the pending `cardRef` is persisted in Room, recovery on relaunch/recomposition resolves the charge via `queryStatus(cardRef)`.

### C3. App Killed After `postOrder` Succeeds on Server but Before Reading Response
1. Before the kill, the order is saved in Room with status `PENDING_SYNC` (or `SYNCING`) and its stable `clientOrderId`.
2. The fake API receives `postOrder(order)`, saves the order under `clientOrderId`, and generates `serverOrderNo`, but the app process dies before reading the HTTP response (or receiving the 500-after-save failure).
3. On next launch, WorkManager (which persists its enqueued `OrderSyncWorker` work request in its own SQLite DB) wakes up when the network constraint is satisfied.
4. `OrderSyncWorker` queries Room for unsynced orders in creation order, finds the order still not `SYNCED`, and sends `postOrder(order)` again with the **exact same `clientOrderId`**.
5. Because the fake API is idempotent on `clientOrderId`, it recognizes the existing order, does **not** create a second order, and returns the original `serverOrderNo` with `duplicate = true`.
6. The worker treats both `duplicate = false` and `duplicate = true` as a successful sync, updates the Room row to `SYNCED` with `serverOrderNo`, and the server still holds exactly 1 order.

### C4. Offline Sale When Phone Clock Says 19 November
The new sale belongs to **20 November 2026** (in `Asia/Dhaka`), **not** 19 November. The app never reads `System.currentTimeMillis()` or `LocalDate.now()` for business dates; instead, it computes server time from the last persisted `(serverEpochMs, elapsedRealtimeMs)` anchor plus the elapsed monotonic time (`SystemClock.elapsedRealtime() - anchorElapsedRealtimeMs`), then converts that instant to `ZoneId.of("Asia/Dhaka")` to derive the business day (`2026-11-20`) and receipt date prefix (`T1-20261120-...`). Even while completely offline and after the user manually moves the phone's wall clock back to 19 November, `elapsedRealtime()` continues ticking forward unaffected, so the sale is accurately assigned to 20 November.
