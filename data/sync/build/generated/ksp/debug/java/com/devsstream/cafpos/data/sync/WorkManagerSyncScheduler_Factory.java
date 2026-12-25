package com.devsstream.cafpos.data.sync;

import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class WorkManagerSyncScheduler_Factory implements Factory<WorkManagerSyncScheduler> {
  private final Provider<Context> contextProvider;

  private WorkManagerSyncScheduler_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public WorkManagerSyncScheduler get() {
    return newInstance(contextProvider.get());
  }

  public static WorkManagerSyncScheduler_Factory create(Provider<Context> contextProvider) {
    return new WorkManagerSyncScheduler_Factory(contextProvider);
  }

  public static WorkManagerSyncScheduler newInstance(Context context) {
    return new WorkManagerSyncScheduler(context);
  }
}
