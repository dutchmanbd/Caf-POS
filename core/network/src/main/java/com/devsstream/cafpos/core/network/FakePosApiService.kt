package com.devsstream.cafpos.core.network

import kotlinx.coroutines.delay
import java.io.IOException
import java.util.Locale
import kotlin.random.Random

class ServerHttp500Exception(message: String) : IOException(message)

interface PosApiService {
    suspend fun getCatalog(): CatalogResponseDto
    suspend fun postOrder(order: OrderSyncDto): PostOrderResponseDto
}

/**
 * In-memory Fake API implementing Appendix C:
 * - getCatalog() returns Appendix A catalog with version and serverTime.
 * - postOrder(order) is idempotent on clientOrderId and returns serverOrderNo, serverTime, duplicate.
 * - Latency 300-2,000 ms; 20% IOException; further 10% HTTP 500 after order saved.
 * - Server clock runs 150 seconds ahead of real time using monotonic elapsed time (immune to phone clock changes).
 * - Test hooks for server time, failures, offline mode, and bumping catalog to v2.
 */
class FakePosApiService(
    private val monotonicClockMs: () -> Long = { System.nanoTime() / 1_000_000L },
    private val random: Random = Random.Default
) : PosApiService {

    private val lock = Any()

    @Volatile
    private var clockAnchorServerMs: Long = System.currentTimeMillis() + SERVER_OFFSET_MS

    @Volatile
    private var clockAnchorMonotonicMs: Long = monotonicClockMs()

    @Volatile
    private var clockFrozen: Boolean = false

    @Volatile
    private var catalogVersion: Int = 1

    @Volatile
    private var customCatalog: CatalogDto? = null

    @Volatile
    private var minLatencyMs: Long = DEFAULT_MIN_LATENCY_MS

    @Volatile
    private var maxLatencyMs: Long = DEFAULT_MAX_LATENCY_MS

    @Volatile
    private var ioFailureProbability: Double = DEFAULT_IO_FAILURE_RATE

    @Volatile
    private var http500AfterSaveProbability: Double = DEFAULT_HTTP_500_AFTER_SAVE_RATE

    @Volatile
    private var networkAvailable: Boolean = true

    @Volatile
    private var forceAlwaysFailIo: Boolean = false

    @Volatile
    private var forceNextIoFailures: Int = 0

    @Volatile
    private var forceNextHttp500AfterSave: Int = 0

    private val savedOrders = LinkedHashMap<String, SavedServerOrder>()

    private data class SavedServerOrder(
        val serverOrderNo: String,
        val order: OrderSyncDto
    )

    fun currentServerTimeMs(): Long {
        if (clockFrozen) return clockAnchorServerMs
        val delta = (monotonicClockMs() - clockAnchorMonotonicMs).coerceAtLeast(0L)
        return clockAnchorServerMs + delta
    }

    override suspend fun getCatalog(): CatalogResponseDto {
        simulateLatency()
        maybeFailIo()
        val catalog = customCatalog ?: AppendixACatalogFactory.create(catalogVersion)
        return CatalogResponseDto(
            version = catalog.version,
            serverTimeMs = currentServerTimeMs(),
            catalog = catalog
        )
    }

    override suspend fun postOrder(order: OrderSyncDto): PostOrderResponseDto {
        simulateLatency()
        maybeFailIo()

        val (serverOrderNo, duplicate) = synchronized(lock) {
            val existing = savedOrders[order.clientOrderId]
            if (existing != null) {
                existing.serverOrderNo to true
            } else {
                val nextNo = "SRV-${String.format(Locale.US, "%04d", savedOrders.size + 1)}"
                savedOrders[order.clientOrderId] = SavedServerOrder(nextNo, order)
                nextNo to false
            }
        }

        val shouldThrow500 = synchronized(lock) {
            if (forceNextHttp500AfterSave > 0) {
                forceNextHttp500AfterSave--
                true
            } else {
                http500AfterSaveProbability > 0.0 && random.nextDouble() < http500AfterSaveProbability
            }
        }
        if (shouldThrow500) {
            throw ServerHttp500Exception("HTTP 500: Internal server error after saving ${order.clientOrderId}")
        }

        return PostOrderResponseDto(
            serverOrderNo = serverOrderNo,
            serverTimeMs = currentServerTimeMs(),
            duplicate = duplicate
        )
    }

    private suspend fun simulateLatency() {
        val min = minLatencyMs
        val max = maxLatencyMs
        if (max <= 0L) return
        val delayMs = if (max <= min) min else random.nextLong(min, max + 1L)
        if (delayMs > 0L) delay(delayMs)
    }

    private fun maybeFailIo() {
        if (!networkAvailable) {
            throw IOException("Network unavailable (offline)")
        }
        val shouldFail = synchronized(lock) {
            when {
                forceAlwaysFailIo -> true
                forceNextIoFailures > 0 -> {
                    forceNextIoFailures--
                    true
                }
                else -> ioFailureProbability > 0.0 && random.nextDouble() < ioFailureProbability
            }
        }
        if (shouldFail) {
            throw IOException("Simulated network IOException")
        }
    }

    fun setServerTime(epochMs: Long, freeze: Boolean = true) {
        clockAnchorServerMs = epochMs
        clockAnchorMonotonicMs = monotonicClockMs()
        clockFrozen = freeze
    }

    fun setLatencyRange(minMs: Long, maxMs: Long) {
        minLatencyMs = minMs
        maxLatencyMs = maxMs
    }

    fun setFailureRates(ioRate: Double, http500AfterSaveRate: Double) {
        ioFailureProbability = ioRate
        http500AfterSaveProbability = http500AfterSaveRate
    }

    fun setNetworkAvailable(available: Boolean) {
        networkAvailable = available
    }

    fun isNetworkAvailable(): Boolean = networkAvailable

    fun forceAlwaysFail(alwaysFail: Boolean) {
        forceAlwaysFailIo = alwaysFail
    }

    fun forceNextIoFailures(count: Int) {
        synchronized(lock) { forceNextIoFailures = count }
    }

    fun forceNextHttp500AfterSave(count: Int) {
        synchronized(lock) { forceNextHttp500AfterSave = count }
    }

    fun bumpCatalogToVersion2() {
        customCatalog = null
        catalogVersion = 2
    }

    fun setCatalog(catalogDto: CatalogDto) {
        customCatalog = catalogDto
        catalogVersion = catalogDto.version
    }

    fun getSavedOrders(): List<OrderSyncDto> = synchronized(lock) {
        savedOrders.values.map { it.order }
    }

    fun getSavedOrderCount(): Int = synchronized(lock) { savedOrders.size }

    fun reset() {
        synchronized(lock) {
            savedOrders.clear()
            forceNextIoFailures = 0
            forceNextHttp500AfterSave = 0
            forceAlwaysFailIo = false
            networkAvailable = true
            catalogVersion = 1
            customCatalog = null
            minLatencyMs = DEFAULT_MIN_LATENCY_MS
            maxLatencyMs = DEFAULT_MAX_LATENCY_MS
            ioFailureProbability = DEFAULT_IO_FAILURE_RATE
            http500AfterSaveProbability = DEFAULT_HTTP_500_AFTER_SAVE_RATE
            clockFrozen = false
            clockAnchorServerMs = System.currentTimeMillis() + SERVER_OFFSET_MS
            clockAnchorMonotonicMs = monotonicClockMs()
        }
    }

    companion object {
        const val SERVER_OFFSET_MS = 150_000L
        const val DEFAULT_MIN_LATENCY_MS = 300L
        const val DEFAULT_MAX_LATENCY_MS = 2_000L
        const val DEFAULT_IO_FAILURE_RATE = 0.20
        const val DEFAULT_HTTP_500_AFTER_SAVE_RATE = 0.10
    }
}
