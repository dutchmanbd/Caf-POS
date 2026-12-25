package com.devsstream.cafpos.data.repository

import com.devsstream.cafpos.core.database.CachedCatalogEntity
import com.devsstream.cafpos.core.database.CafPosDao
import com.devsstream.cafpos.core.model.Catalog
import com.devsstream.cafpos.core.network.AppendixACatalogFactory
import com.devsstream.cafpos.core.network.CatalogDto
import com.devsstream.cafpos.core.network.PosApiService
import com.devsstream.cafpos.core.network.toDomain
import com.devsstream.cafpos.domain.orders.CatalogRepository
import com.devsstream.cafpos.domain.orders.ServerClockProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CatalogRepositoryImpl @Inject constructor(
    private val api: PosApiService,
    private val dao: CafPosDao,
    private val serverClockProvider: ServerClockProvider
) : CatalogRepository {

    private val json = Json { ignoreUnknownKeys = true }
    private val _catalogFlow = MutableStateFlow<Catalog?>(null)
    override val catalogFlow: Flow<Catalog?> = _catalogFlow.asStateFlow()

    override suspend fun refreshCatalog(): Result<Catalog> {
        return try {
            val response = api.getCatalog()
            serverClockProvider.updateFromServerTime(response.serverTimeMs)
            val catalog = response.catalog.toDomain()
            dao.upsertCachedCatalog(
                CachedCatalogEntity(
                    id = 1,
                    version = response.version,
                    catalogJson = json.encodeToString(response.catalog)
                )
            )
            _catalogFlow.value = catalog
            Result.success(catalog)
        } catch (e: Exception) {
            val fallback = getCachedCatalog()
            if (fallback != null) {
                _catalogFlow.value = fallback
            }
            Result.failure(e)
        }
    }

    override suspend fun getCachedCatalog(): Catalog? {
        _catalogFlow.value?.let { return it }
        val cached = dao.getCachedCatalog()
        if (cached != null) {
            val dto: CatalogDto = json.decodeFromString(cached.catalogJson)
            val domain = dto.toDomain()
            _catalogFlow.value = domain
            return domain
        }
        val bootstrap = AppendixACatalogFactory.create(1).toDomain()
        _catalogFlow.value = bootstrap
        return bootstrap
    }
}
