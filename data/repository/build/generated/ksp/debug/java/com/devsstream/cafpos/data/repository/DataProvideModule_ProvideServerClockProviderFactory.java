package com.devsstream.cafpos.data.repository;

import com.devsstream.cafpos.core.database.CafPosDao;
import com.devsstream.cafpos.core.network.FakePosApiService;
import com.devsstream.cafpos.domain.orders.ServerClockProvider;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class DataProvideModule_ProvideServerClockProviderFactory implements Factory<ServerClockProvider> {
  private final Provider<CafPosDao> daoProvider;

  private final Provider<FakePosApiService> fakeApiProvider;

  private DataProvideModule_ProvideServerClockProviderFactory(Provider<CafPosDao> daoProvider,
      Provider<FakePosApiService> fakeApiProvider) {
    this.daoProvider = daoProvider;
    this.fakeApiProvider = fakeApiProvider;
  }

  @Override
  public ServerClockProvider get() {
    return provideServerClockProvider(daoProvider.get(), fakeApiProvider.get());
  }

  public static DataProvideModule_ProvideServerClockProviderFactory create(
      Provider<CafPosDao> daoProvider, Provider<FakePosApiService> fakeApiProvider) {
    return new DataProvideModule_ProvideServerClockProviderFactory(daoProvider, fakeApiProvider);
  }

  public static ServerClockProvider provideServerClockProvider(CafPosDao dao,
      FakePosApiService fakeApi) {
    return Preconditions.checkNotNullFromProvides(DataProvideModule.INSTANCE.provideServerClockProvider(dao, fakeApi));
  }
}
