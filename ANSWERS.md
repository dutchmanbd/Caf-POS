# Engine Answers (Q1–Q6)

All numbers below were produced directly by our pricing engine (`PriceOrderUseCase` / `priceOrder`).

**Command to reproduce & print all engine outputs:**
```bash
./gradlew :domain:pricing:test :data:repository:testDebugUnitTest --info
```
- Q1–Q4 are printed by `:data:repository` `PaymentAndSyncRepositoryTest` (`TC-18`).
- Q6 is printed by `:domain:pricing` `PriceOrderUseCaseTest` (`TC-06`).
- Q5 is verified by `:data:repository` `PaymentAndSyncRepositoryTest` (`TC-12`).

---

## Q1. Payable of Each Appendix B Order (O1–O6) and Day's Total (20 Nov 2026)

| Order | Server Time (Asia/Dhaka) | Payable (BDT) |
|---|---|---:|
| **O1** | 08:40 | **347** |
| **O2** | 15:10 | **876** |
| **O3** | 16:59 | **988** |
| **O4** | 17:00 | **1,213** |
| **O5** | 11:20 | **520** |
| **O6** | 15:45 | **970** |
| **Day Total** | — | **4,914** |

---

## Q2. Cash Total and Card Total for 20 November 2026

- **Cash total:** **2,325 BDT** (`O1: 347 + O3 cash part: 488 + O5: 520 + O6: 970`)
- **Card total:** **2,589 BDT** (`O2: 876 + O3 card part: 500 + O4: 1,213`)
- Check: `2,325 + 2,589 = 4,914 BDT`

---

## Q3. Top Item by Units Sold

- **Top item:** **Croissant**
- **Units sold:** **9** (`O1: 1 + O4: 2 + O6: 6 = 9`; free bakery units from P1 count as sold)

---

## Q4. Step-by-Step Working for O3 (Showing Every Rounding)

**Order O3:** `2026-11-20 16:59:00` (`Asia/Dhaka`), `Iced Tea Large x3`, `Chicken Sandwich x2`, coupon `DEVS10`, payment `Card 500, rest cash`.

1. **Step 1 — Line totals (in poisha):**
   - `Iced Tea Large`: base `12,000` + Large `3,000` = `15,000` poisha (`150.00 BDT`) × `3` = `45,000` poisha (`450.00 BDT`)
   - `Chicken Sandwich`: base `32,000` poisha (`320.00 BDT`) × `2` = `64,000` poisha (`640.00 BDT`)
   - Raw lines sum = `45,000 + 64,000 = 109,000` poisha (`1,090.00 BDT`)
2. **Step 2 — P1 Bakery 3-for-2:**
   - `0` bakery units → `P1 = 0` poisha (`0.00 BDT`).
3. **Step 3 — P2 Happy Hour (`15:00:00 <= 16:59:00 < 17:00:00` → active):**
   - `10%` of BEVERAGE line (`45,000` poisha): `(45,000 × 10 + 50) / 100 = 4,500` poisha (`45.00 BDT`, exact).
4. **Step 4 — Subtotal:**
   - `109,000 - 0 - 4,500 = 104,500` poisha (`1,045.00 BDT`).
5. **Step 5 — Order discount (larger of T1 vs C1):**
   - `T1`: subtotal `104,500 >= 100,000` → `8,000` poisha (`80.00 BDT`).
   - `C1 (DEVS10)`: valid (`20 Nov < 1 Dec 2026`), `10%` of `104,500`: `(104,500 × 10 + 50) / 100 = 10,450` poisha (`104.50 BDT`, exact; below `12,000` cap).
   - `C1 (10,450) > T1 (8,000)` → **C1 applies**.
   - Discounted subtotal = `104,500 - 10,450 = 94,050` poisha (`940.50 BDT`).
6. **Step 6 — VAT (5%) & Final Payable:**
   - Exact 5% VAT = `94,050 × 0.05 = 4,702.5` poisha (`47.025 BDT`).
   - **Rounding 1 (VAT half-up to nearest poisha):** `(94,050 × 5 + 50) / 100 = 470,300 / 100 = 4,703` poisha (`47.03 BDT`).
   - Exact total = `94,050 + 4,703 = 98,753` poisha (`987.53 BDT`).
   - **Rounding 2 (Payable half-up to whole BDT):** `((98,753 + 50) / 100) × 100 = 98,800` poisha (**988 BDT**).
   - Split payment: Card = `500 BDT`, Cash = `988 - 500 = 488 BDT`.

---

## Q5. Card Payment of 1,077 BDT — Second-by-Second Walkthrough

- **t = 0.0 s:** Before calling the terminal, the app generates `clientOrderId` and `cardRef` and saves the order in Room with status `PENDING_PAYMENT` and a `PENDING` card payment row (`cardRef`). `CardTerminalGatewayImpl.charge(107_700, cardRef)` checks `terminal.queryStatus(cardRef)` → `"NOT_FOUND"`, then starts a `withTimeoutOrNull(15_000L)` and calls `LegacyCardTerminal.charge(107_700, cardRef, callback)` once (`attempts(cardRef)` becomes `1`). Inside the terminal, `tail = (107_700 / 100) % 100 = 77`, so the terminal records `status[cardRef] = "APPROVED"` and returns immediately **without** scheduling any callback.
- **t = 0.1 s – 14.9 s:** The UI shows a "Waiting for terminal (auto-checks after 15s)…" spinner with the Charge button disabled. No second `charge()` call is made.
- **t = 15.0 s:** `withTimeoutOrNull(15_000L)` expires and returns `null`, cancelling the callback coroutine (setting `completed = true`). The wrapper immediately calls `terminal.queryStatus(cardRef)` (never `charge()`).
- **t = 15.0 s (post-query):** `queryStatus(cardRef)` returns `"APPROVED"`. The gateway returns `CardPaymentResult.Approved`. The ViewModel updates the card payment to `APPROVED`, atomically finalizes the order in Room as `PENDING_SYNC` with a local receipt number (`T1-yyyyMMdd-xxxx`), schedules WorkManager sync, and shows "Done".
- **Charges at the terminal afterwards:** **Exactly 1** (`terminal.attempts(cardRef) == 1`).

---

## Q6. Adding One More Brownie to the TC-06 Order

Order becomes: `X x2`, `Croissant x2`, `Brownie x3` at `20 Nov 2026 15:30` (`Asia/Dhaka`), coupon `DEVS10`.

- Raw lines total = `82,000 + 30,000 + 36,000 = 148,000` poisha (`1,480.00 BDT`)
- **P1 Bakery 3-for-2 = `12,000` poisha (`120.00 BDT`)** — unchanged!
- **P2 Happy Hour = `8,200` poisha (`82.00 BDT`)**
- Subtotal = `148,000 - 12,000 - 8,200 = 127,800` poisha (`1,278.00 BDT`)
- Order discount: `C1 = min(10% of 127,800 = 12,780, cap 12,000) = 12,000` poisha (`120.00 BDT`, wins over `T1 = 8,000`)
- Discounted subtotal = `127,800 - 12,000 = 115,800` poisha (`1,158.00 BDT`)
- VAT (5%) = `(115,800 × 5 + 50) / 100 = 5,790` poisha (`57.90 BDT`)
- Exact total = `115,800 + 5,790 = 121,590` poisha (`1,215.90 BDT`)
- **Payable (rounded half-up to whole BDT):** **1,216 BDT**

**Why P1 did not change:** P1 awards `floor(bakeryUnits / 3)` cheapest bakery units for free. TC-06 had `2 + 2 = 4` bakery units (`floor(4 / 3) = 1` free Brownie = `120.00 BDT`). Adding one more Brownie brings total bakery units to `2 + 3 = 5`, and `floor(5 / 3)` is still `1` — a second free bakery unit is only unlocked at `6` bakery units.
