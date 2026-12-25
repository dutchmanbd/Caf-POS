package com.devsstream.cafpos.data.repository;

import com.devsstream.cafpos.core.database.CafPosDao;
import com.devsstream.cafpos.core.network.PosApiService;
import com.devsstream.cafpos.domain.orders.ServerClockProvider;
import com.devsstream.cafpos.domain.orders.SyncScheduler;
import com.devsstream.cafpos.domain.pricing.PriceOrderUseCase;
import com.devsstream.cafpos.domain.sales.ComputeDailySalesSummaryUseCase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class OrderRepositoryImpl_Factory implements Factory<OrderRepositoryImpl> {
  private final Provider<CafPosDao> daoProvider;

  private final Provider<PosApiService> apiProvider;

  private final Provider<ServerClockProvider> serverClockProvider;

  private final Provider<PriceOrderUseCase> priceOrderUseCaseProvider;

  private final Provider<ComputeDailySalesSummaryUseCase> computeDailySalesSummaryUseCaseProvider;

  private final Provider<SyncScheduler> syncSchedulerProvider;

  private OrderRepositoryImpl_Factory(Provider<CafPosDao> daoProvider,
      Provider<PosApiService> apiProvider, Provider<ServerClockProvider> serverClockProvider,
      Provider<PriceOrderUseCase> priceOrderUseCaseProvider,
      Provider<ComputeDailySalesSummaryUseCase> computeDailySalesSummaryUseCaseProvider,
      Provider<SyncScheduler> syncSchedulerProvider) {
    this.daoProvider = daoProvider;
    this.apiProvider = apiProvider;
    this.serverClockProvider = serverClockProvider;
    this.priceOrderUseCaseProvider = priceOrderUseCaseProvider;
    this.computeDailySalesSummaryUseCaseProvider = computeDailySalesSummaryUseCaseProvider;
    this.syncSchedulerProvider = syncSchedulerProvider;
  }

  @Override
  public OrderRepositoryImpl get() {
    return newInstance(daoProvider.get(), apiProvider.get(), serverClockProvider.get(), priceOrderUseCaseProvider.get(), computeDailySalesSummaryUseCaseProvider.get(), syncSchedulerProvider.get());
  }

  public static OrderRepositoryImpl_Factory create(Provider<CafPosDao> daoProvider,
      Provider<PosApiService> apiProvider, Provider<ServerClockProvider> serverClockProvider,
      Provider<PriceOrderUseCase> priceOrderUseCaseProvider,
      Provider<ComputeDailySalesSummaryUseCase> computeDailySalesSummaryUseCaseProvider,
      Provider<SyncScheduler> syncSchedulerProvider) {
    return new OrderRepositoryImpl_Factory(daoProvider, apiProvider, serverClockProvider, priceOrderUseCaseProvider, computeDailySalesSummaryUseCaseProvider, syncSchedulerProvider);
  }

  public static OrderRepositoryImpl newInstance(CafPosDao dao, PosApiService api,
      ServerClockProvider serverClockProvider, PriceOrderUseCase priceOrderUseCase,
      ComputeDailySalesSummaryUseCase computeDailySalesSummaryUseCase,
      SyncScheduler syncScheduler) {
    return new OrderRepositoryImpl(dao, api, serverClockProvider, priceOrderUseCase, computeDailySalesSummaryUseCase, syncScheduler);
  }
}
