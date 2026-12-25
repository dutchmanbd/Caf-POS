package com.devsstream.cafpos.data.repository;

import com.devsstream.cafpos.core.network.FakePosApiService;
import com.devsstream.cafpos.core.network.PosApiService;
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
public final class DataProvideModule_ProvidePosApiServiceFactory implements Factory<PosApiService> {
  private final Provider<FakePosApiService> fakeProvider;

  private DataProvideModule_ProvidePosApiServiceFactory(Provider<FakePosApiService> fakeProvider) {
    this.fakeProvider = fakeProvider;
  }

  @Override
  public PosApiService get() {
    return providePosApiService(fakeProvider.get());
  }

  public static DataProvideModule_ProvidePosApiServiceFactory create(
      Provider<FakePosApiService> fakeProvider) {
    return new DataProvideModule_ProvidePosApiServiceFactory(fakeProvider);
  }

  public static PosApiService providePosApiService(FakePosApiService fake) {
    return Preconditions.checkNotNullFromProvides(DataProvideModule.INSTANCE.providePosApiService(fake));
  }
}
