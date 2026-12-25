package com.devsstream.cafpos.feature.sales;

import com.devsstream.cafpos.domain.orders.ServerClockProvider;
import com.devsstream.cafpos.domain.sales.ObserveDailySalesSummaryUseCase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class SummaryViewModel_Factory implements Factory<SummaryViewModel> {
  private final Provider<ObserveDailySalesSummaryUseCase> observeDailySalesSummaryUseCaseProvider;

  private final Provider<ServerClockProvider> serverClockProvider;

  private SummaryViewModel_Factory(
      Provider<ObserveDailySalesSummaryUseCase> observeDailySalesSummaryUseCaseProvider,
      Provider<ServerClockProvider> serverClockProvider) {
    this.observeDailySalesSummaryUseCaseProvider = observeDailySalesSummaryUseCaseProvider;
    this.serverClockProvider = serverClockProvider;
  }

  @Override
  public SummaryViewModel get() {
    return newInstance(observeDailySalesSummaryUseCaseProvider.get(), serverClockProvider.get());
  }

  public static SummaryViewModel_Factory create(
      Provider<ObserveDailySalesSummaryUseCase> observeDailySalesSummaryUseCaseProvider,
      Provider<ServerClockProvider> serverClockProvider) {
    return new SummaryViewModel_Factory(observeDailySalesSummaryUseCaseProvider, serverClockProvider);
  }

  public static SummaryViewModel newInstance(
      ObserveDailySalesSummaryUseCase observeDailySalesSummaryUseCase,
      ServerClockProvider serverClockProvider) {
    return new SummaryViewModel(observeDailySalesSummaryUseCase, serverClockProvider);
  }
}
