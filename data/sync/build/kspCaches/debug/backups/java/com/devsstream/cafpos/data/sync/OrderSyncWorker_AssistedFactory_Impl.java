package com.devsstream.cafpos.data.sync;

import android.content.Context;
import androidx.work.WorkerParameters;
import dagger.internal.DaggerGenerated;
import dagger.internal.InstanceFactory;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class OrderSyncWorker_AssistedFactory_Impl implements OrderSyncWorker_AssistedFactory {
  private final OrderSyncWorker_Factory delegateFactory;

  OrderSyncWorker_AssistedFactory_Impl(OrderSyncWorker_Factory delegateFactory) {
    this.delegateFactory = delegateFactory;
  }

  @Override
  public OrderSyncWorker create(Context p0, WorkerParameters p1) {
    return delegateFactory.get(p0, p1);
  }

  public static Provider<OrderSyncWorker_AssistedFactory> create(
      OrderSyncWorker_Factory delegateFactory) {
    return InstanceFactory.create(new OrderSyncWorker_AssistedFactory_Impl(delegateFactory));
  }

  public static dagger.internal.Provider<OrderSyncWorker_AssistedFactory> createFactoryProvider(
      OrderSyncWorker_Factory delegateFactory) {
    return InstanceFactory.create(new OrderSyncWorker_AssistedFactory_Impl(delegateFactory));
  }
}
