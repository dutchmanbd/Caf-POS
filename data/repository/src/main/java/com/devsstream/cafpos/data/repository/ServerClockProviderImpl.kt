package com.devsstream.cafpos.data.repository

import com.devsstream.cafpos.core.common.CafPosTime
import com.devsstream.cafpos.core.database.CafPosDao
import com.devsstream.cafpos.core.database.ServerClockAnchorEntity
import com.devsstream.cafpos.core.network.FakePosApiService
import com.devsstream.cafpos.domain.orders.ServerClockProvider
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Instant
import java.time.LocalDate

/**
 * Maintains server time offline and across app restarts using a persisted
 * (serverEpochMs, elapsedRealtimeMs) anchor (Decision D1).
 * Never uses device wall clock once anchored.
 */
class ServerClockProviderImpl(
    private val dao: CafPosDao,
    private val elapsedRealtimeMsProvider: () -> Long,
    private val bootstrapServerTimeMs: () -> Long = {
        System.currentTimeMillis() + FakePosApiService.SERVER_OFFSET_MS
    }
) : ServerClockProvider {

    private val mutex = Mutex()
    private var cachedAnchor: ServerClockAnchorEntity? = null

    override suspend fun now(): Instant = mutex.withLock {
        val anchor = ensureAnchorLoaded()
        val elapsedDelta = (elapsedRealtimeMsProvider() - anchor.elapsedRealtimeMs).coerceAtLeast(0L)
        Instant.ofEpochMilli(anchor.serverEpochMs + elapsedDelta)
    }

    override suspend fun currentBusinessDate(): LocalDate {
        return now().atZone(CafPosTime.DHAKA_ZONE).toLocalDate()
    }

    override suspend fun updateFromServerTime(serverEpochMs: Long) = mutex.withLock {
        val anchor = ServerClockAnchorEntity(
            id = 1,
            serverEpochMs = serverEpochMs,
            elapsedRealtimeMs = elapsedRealtimeMsProvider()
        )
        cachedAnchor = anchor
        dao.upsertClockAnchor(anchor)
    }

    private suspend fun ensureAnchorLoaded(): ServerClockAnchorEntity {
        cachedAnchor?.let { return it }
        val persisted = dao.getClockAnchor()
        if (persisted != null) {
            cachedAnchor = persisted
            return persisted
        }
        val initial = ServerClockAnchorEntity(
            id = 1,
            serverEpochMs = bootstrapServerTimeMs(),
            elapsedRealtimeMs = elapsedRealtimeMsProvider()
        )
        cachedAnchor = initial
        dao.upsertClockAnchor(initial)
        return initial
    }
}
