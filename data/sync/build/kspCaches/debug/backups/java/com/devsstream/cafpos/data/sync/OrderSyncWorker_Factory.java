package com.devsstream.cafpos.data.sync;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.devsstream.cafpos.domain.orders.OrderRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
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
public final class OrderSyncWorker_Factory {
  private final Provider<OrderRepository> orderRepositoryProvider;

  private OrderSyncWorker_Factory(Provider<OrderRepository> orderRepositoryProvider) {
    this.orderRepositoryProvider = orderRepositoryProvider;
  }

  public OrderSyncWorker get(Context appContext, WorkerParameters workerParams) {
    return newInstance(appContext, workerParams, orderRepositoryProvider.get());
  }

  public static OrderSyncWorker_Factory create(Provider<OrderRepository> orderRepositoryProvider) {
    return new OrderSyncWorker_Factory(orderRepositoryProvider);
  }

  public static OrderSyncWorker newInstance(Context appContext, WorkerParameters workerParams,
      OrderRepository orderRepository) {
    return new OrderSyncWorker(appContext, workerParams, orderRepository);
  }
}
