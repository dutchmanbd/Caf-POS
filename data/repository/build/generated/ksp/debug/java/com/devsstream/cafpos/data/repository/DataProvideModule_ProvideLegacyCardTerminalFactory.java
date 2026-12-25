package com.devsstream.cafpos.data.repository;

import com.devsstream.terminal.LegacyCardTerminal;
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
public final class DataProvideModule_ProvideLegacyCardTerminalFactory implements Factory<LegacyCardTerminal> {
  @Override
  public LegacyCardTerminal get() {
    return provideLegacyCardTerminal();
  }

  public static DataProvideModule_ProvideLegacyCardTerminalFactory create() {
    return InstanceHolder.INSTANCE;
  }

  public static LegacyCardTerminal provideLegacyCardTerminal() {
    return Preconditions.checkNotNullFromProvides(DataProvideModule.INSTANCE.provideLegacyCardTerminal());
  }

  private static final class InstanceHolder {
    static final DataProvideModule_ProvideLegacyCardTerminalFactory INSTANCE = new DataProvideModule_ProvideLegacyCardTerminalFactory();
  }
}
