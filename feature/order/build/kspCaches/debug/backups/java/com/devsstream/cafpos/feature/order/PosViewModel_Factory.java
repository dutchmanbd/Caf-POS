package com.devsstream.cafpos.feature.order;

import com.devsstream.cafpos.domain.orders.CatalogRepository;
import com.devsstream.cafpos.domain.orders.OrderRepository;
import com.devsstream.cafpos.domain.orders.ServerClockProvider;
import com.devsstream.cafpos.domain.payment.CardTerminalGateway;
import com.devsstream.cafpos.domain.pricing.PriceOrderUseCase;
import com.devsstream.cafpos.domain.validation.ValidateSelectionUseCase;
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
public final class PosViewModel_Factory implements Factory<PosViewModel> {
  private final Provider<CatalogRepository> catalogRepositoryProvider;

  private final Provider<OrderRepository> orderRepositoryProvider;

  private final Provider<ServerClockProvider> serverClockProvider;

  private final Provider<CardTerminalGateway> cardTerminalGatewayProvider;

  private final Provider<ValidateSelectionUseCase> validateSelectionUseCaseProvider;

  private final Provider<PriceOrderUseCase> priceOrderUseCaseProvider;

  private PosViewModel_Factory(Provider<CatalogRepository> catalogRepositoryProvider,
      Provider<OrderRepository> orderRepositoryProvider,
      Provider<ServerClockProvider> serverClockProvider,
      Provider<CardTerminalGateway> cardTerminalGatewayProvider,
      Provider<ValidateSelectionUseCase> validateSelectionUseCaseProvider,
      Provider<PriceOrderUseCase> priceOrderUseCaseProvider) {
    this.catalogRepositoryProvider = catalogRepositoryProvider;
    this.orderRepositoryProvider = orderRepositoryProvider;
    this.serverClockProvider = serverClockProvider;
    this.cardTerminalGatewayProvider = cardTerminalGatewayProvider;
    this.validateSelectionUseCaseProvider = validateSelectionUseCaseProvider;
    this.priceOrderUseCaseProvider = priceOrderUseCaseProvider;
  }

  @Override
  public PosViewModel get() {
    return newInstance(catalogRepositoryProvider.get(), orderRepositoryProvider.get(), serverClockProvider.get(), cardTerminalGatewayProvider.get(), validateSelectionUseCaseProvider.get(), priceOrderUseCaseProvider.get());
  }

  public static PosViewModel_Factory create(Provider<CatalogRepository> catalogRepositoryProvider,
      Provider<OrderRepository> orderRepositoryProvider,
      Provider<ServerClockProvider> serverClockProvider,
      Provider<CardTerminalGateway> cardTerminalGatewayProvider,
      Provider<ValidateSelectionUseCase> validateSelectionUseCaseProvider,
      Provider<PriceOrderUseCase> priceOrderUseCaseProvider) {
    return new PosViewModel_Factory(catalogRepositoryProvider, orderRepositoryProvider, serverClockProvider, cardTerminalGatewayProvider, validateSelectionUseCaseProvider, priceOrderUseCaseProvider);
  }

  public static PosViewModel newInstance(CatalogRepository catalogRepository,
      OrderRepository orderRepository, ServerClockProvider serverClockProvider,
      CardTerminalGateway cardTerminalGateway, ValidateSelectionUseCase validateSelectionUseCase,
      PriceOrderUseCase priceOrderUseCase) {
    return new PosViewModel(catalogRepository, orderRepository, serverClockProvider, cardTerminalGateway, validateSelectionUseCase, priceOrderUseCase);
  }
}
