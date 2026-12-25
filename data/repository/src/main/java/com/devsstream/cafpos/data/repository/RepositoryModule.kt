package com.devsstream.cafpos.data.repository

import android.os.SystemClock
import com.devsstream.cafpos.core.database.CafPosDao
import com.devsstream.cafpos.core.network.FakePosApiService
import com.devsstream.cafpos.core.network.PosApiService
import com.devsstream.cafpos.domain.orders.CatalogRepository
import com.devsstream.cafpos.domain.orders.OrderRepository
import com.devsstream.cafpos.domain.orders.ServerClockProvider
import com.devsstream.cafpos.domain.payment.CardTerminalGateway
import com.devsstream.terminal.LegacyCardTerminal
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryBindModule {

    @Binds
    @Singleton
    abstract fun bindCatalogRepository(impl: CatalogRepositoryImpl): CatalogRepository

    @Binds
    @Singleton
    abstract fun bindOrderRepository(impl: OrderRepositoryImpl): OrderRepository
}

@Module
@InstallIn(SingletonComponent::class)
object DataProvideModule {

    @Provides
    @Singleton
    fun provideFakePosApiService(): FakePosApiService =
        FakePosApiService(monotonicClockMs = { SystemClock.elapsedRealtime() })

    @Provides
    @Singleton
    fun providePosApiService(fake: FakePosApiService): PosApiService = fake

    @Provides
    @Singleton
    fun provideLegacyCardTerminal(): LegacyCardTerminal = LegacyCardTerminal()

    @Provides
    @Singleton
    fun provideCardTerminalGateway(terminal: LegacyCardTerminal): CardTerminalGateway =
        CardTerminalGatewayImpl(terminal)

    @Provides
    @Singleton
    fun provideServerClockProvider(
        dao: CafPosDao,
        fakeApi: FakePosApiService
    ): ServerClockProvider = ServerClockProviderImpl(
        dao = dao,
        elapsedRealtimeMsProvider = { SystemClock.elapsedRealtime() },
        bootstrapServerTimeMs = { fakeApi.currentServerTimeMs() }
    )
}
