package com.devsstream.cafpos.data.repository;

import com.devsstream.cafpos.domain.payment.CardTerminalGateway;
import com.devsstream.terminal.LegacyCardTerminal;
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
public final class DataProvideModule_ProvideCardTerminalGatewayFactory implements Factory<CardTerminalGateway> {
  private final Provider<LegacyCardTerminal> terminalProvider;

  private DataProvideModule_ProvideCardTerminalGatewayFactory(
      Provider<LegacyCardTerminal> terminalProvider) {
    this.terminalProvider = terminalProvider;
  }

  @Override
  public CardTerminalGateway get() {
    return provideCardTerminalGateway(terminalProvider.get());
  }

  public static DataProvideModule_ProvideCardTerminalGatewayFactory create(
      Provider<LegacyCardTerminal> terminalProvider) {
    return new DataProvideModule_ProvideCardTerminalGatewayFactory(terminalProvider);
  }

  public static CardTerminalGateway provideCardTerminalGateway(LegacyCardTerminal terminal) {
    return Preconditions.checkNotNullFromProvides(DataProvideModule.INSTANCE.provideCardTerminalGateway(terminal));
  }
}
