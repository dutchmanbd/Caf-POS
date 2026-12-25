package com.devsstream.cafpos.data.sync;

import androidx.hilt.work.WorkerAssistedFactory;
import androidx.work.ListenableWorker;
import dagger.Binds;
import dagger.Module;
import dagger.hilt.InstallIn;
import dagger.hilt.codegen.OriginatingElement;
import dagger.hilt.components.SingletonComponent;
import dagger.multibindings.IntoMap;
import dagger.multibindings.StringKey;
import javax.annotation.processing.Generated;

@Generated("androidx.hilt.AndroidXHiltProcessor")
@Module
@InstallIn(SingletonComponent.class)
@OriginatingElement(
    topLevelClass = OrderSyncWorker.class
)
public interface OrderSyncWorker_HiltModule {
  @Binds
  @IntoMap
  @StringKey("com.devsstream.cafpos.data.sync.OrderSyncWorker")
  WorkerAssistedFactory<? extends ListenableWorker> bind(OrderSyncWorker_AssistedFactory factory);
}
