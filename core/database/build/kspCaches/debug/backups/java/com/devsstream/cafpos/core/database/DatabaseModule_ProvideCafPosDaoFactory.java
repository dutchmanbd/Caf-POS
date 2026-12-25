package com.devsstream.cafpos.core.database;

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
public final class DatabaseModule_ProvideCafPosDaoFactory implements Factory<CafPosDao> {
  private final Provider<CafPosDatabase> dbProvider;

  private DatabaseModule_ProvideCafPosDaoFactory(Provider<CafPosDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public CafPosDao get() {
    return provideCafPosDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideCafPosDaoFactory create(Provider<CafPosDatabase> dbProvider) {
    return new DatabaseModule_ProvideCafPosDaoFactory(dbProvider);
  }

  public static CafPosDao provideCafPosDao(CafPosDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideCafPosDao(db));
  }
}
