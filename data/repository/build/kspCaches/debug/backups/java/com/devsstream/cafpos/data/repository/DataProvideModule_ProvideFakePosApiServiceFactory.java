package com.devsstream.cafpos.data.repository;

import com.devsstream.cafpos.core.network.FakePosApiService;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class DataProvideModule_ProvideFakePosApiServiceFactory implements Factory<FakePosApiService> {
  @Override
  public FakePosApiService get() {
    return provideFakePosApiService();
  }

  public static DataProvideModule_ProvideFakePosApiServiceFactory create() {
    return InstanceHolder.INSTANCE;
  }

  public static FakePosApiService provideFakePosApiService() {
    return Preconditions.checkNotNullFromProvides(DataProvideModule.INSTANCE.provideFakePosApiService());
  }

  private static final class InstanceHolder {
    static final DataProvideModule_ProvideFakePosApiServiceFactory INSTANCE = new DataProvideModule_ProvideFakePosApiServiceFactory();
  }
}
