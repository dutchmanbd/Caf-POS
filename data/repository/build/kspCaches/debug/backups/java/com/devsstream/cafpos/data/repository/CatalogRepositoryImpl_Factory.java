package com.devsstream.cafpos.data.repository;

import com.devsstream.cafpos.core.database.CafPosDao;
import com.devsstream.cafpos.core.network.PosApiService;
import com.devsstream.cafpos.domain.orders.ServerClockProvider;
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
public final class CatalogRepositoryImpl_Factory implements Factory<CatalogRepositoryImpl> {
  private final Provider<PosApiService> apiProvider;

  private final Provider<CafPosDao> daoProvider;

  private final Provider<ServerClockProvider> serverClockProvider;

  private CatalogRepositoryImpl_Factory(Provider<PosApiService> apiProvider,
      Provider<CafPosDao> daoProvider, Provider<ServerClockProvider> serverClockProvider) {
    this.apiProvider = apiProvider;
    this.daoProvider = daoProvider;
    this.serverClockProvider = serverClockProvider;
  }

  @Override
  public CatalogRepositoryImpl get() {
    return newInstance(apiProvider.get(), daoProvider.get(), serverClockProvider.get());
  }

  public static CatalogRepositoryImpl_Factory create(Provider<PosApiService> apiProvider,
      Provider<CafPosDao> daoProvider, Provider<ServerClockProvider> serverClockProvider) {
    return new CatalogRepositoryImpl_Factory(apiProvider, daoProvider, serverClockProvider);
  }

  public static CatalogRepositoryImpl newInstance(PosApiService api, CafPosDao dao,
      ServerClockProvider serverClockProvider) {
    return new CatalogRepositoryImpl(api, dao, serverClockProvider);
  }
}
