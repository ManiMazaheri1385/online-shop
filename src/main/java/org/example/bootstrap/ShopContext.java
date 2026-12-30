package org.example.bootstrap;

import org.example.cli.CliDependencies;
import org.example.repository.CartRepository;
import org.example.repository.CategoryRepository;
import org.example.repository.OrderRepository;
import org.example.repository.ProductRepository;
import org.example.repository.RatingRepository;
import org.example.repository.ReviewRepository;
import org.example.repository.StockChangeRepository;
import org.example.repository.TransactionRepository;
import org.example.repository.UserRepository;
import org.example.repository.memory.InMemoryCartRepository;
import org.example.repository.memory.InMemoryCategoryRepository;
import org.example.repository.memory.InMemoryOrderRepository;
import org.example.repository.memory.InMemoryProductRepository;
import org.example.repository.memory.InMemoryRatingRepository;
import org.example.repository.memory.InMemoryReviewRepository;
import org.example.repository.memory.InMemoryStockChangeRepository;
import org.example.repository.memory.InMemoryTransactionRepository;
import org.example.repository.memory.InMemoryUserRepository;
import org.example.service.AddressService;
import org.example.service.AuthService;
import org.example.service.CartService;
import org.example.service.CategoryService;
import org.example.service.InventoryService;
import org.example.service.OrderFulfillmentService;
import org.example.service.OrderService;
import org.example.service.PaymentService;
import org.example.service.ProductService;
import org.example.service.ReviewService;
import org.example.service.SessionContext;
import org.example.service.UserService;
import org.example.service.gateway.GatewaySimulationControl;
import org.example.service.gateway.PaymentGateway;
import org.example.service.gateway.SimulatedPaymentGateway;
import org.example.service.port.CategoryReader;
import org.example.service.port.OrderFulfillmentHandler;
import org.example.service.port.PasswordEncoder;
import org.example.service.port.ProductAdminOperations;
import org.example.service.port.ProductCatalogReader;
import org.example.service.port.SessionManager;
import org.example.service.port.SessionReader;
import org.example.service.security.Sha256PasswordEncoder;
import org.example.service.strategy.ProductFilterSpecFactory;
import org.example.service.strategy.SortStrategyRegistry;

import java.util.Optional;

/**
 * Application Composition Root located outside {@code cli}, {@code service}, and
 * {@code repository}. Instantiates concrete in-memory repositories once, injects shared instances
 * into services through repository interfaces, and exposes a narrow {@link CliDependencies} bundle
 * for the CLI layer.
 */
public class ShopContext {
  private final SessionManager session;
  private final PaymentGateway paymentGateway;
  private final GatewaySimulationControl simulationControl;
  private final UserService userService;
  private final AddressService addressService;
  private final AuthService authService;
  private final CategoryService categoryService;
  private final ProductService productService;
  private final InventoryService inventoryService;
  private final CartService cartService;
  private final OrderService orderService;
  private final OrderFulfillmentHandler fulfillmentHandler;
  private final PaymentService paymentService;
  private final ReviewService reviewService;

  public ShopContext() {
    this(new SimulatedPaymentGateway(), new Sha256PasswordEncoder());
  }

  public ShopContext(PaymentGateway paymentGateway, PasswordEncoder passwordEncoder) {
    this.session = new SessionContext();
    this.paymentGateway = paymentGateway;
    this.simulationControl = (paymentGateway instanceof GatewaySimulationControl control)
        ? control : null;

    UserRepository userRepository = new InMemoryUserRepository();
    CategoryRepository categoryRepository = new InMemoryCategoryRepository();
    ProductRepository productRepository = new InMemoryProductRepository();
    CartRepository cartRepository = new InMemoryCartRepository();
    OrderRepository orderRepository = new InMemoryOrderRepository();
    ReviewRepository reviewRepository = new InMemoryReviewRepository();
    RatingRepository ratingRepository = new InMemoryRatingRepository();
    StockChangeRepository stockChangeRepository = new InMemoryStockChangeRepository();
    TransactionRepository transactionRepository = new InMemoryTransactionRepository();

    SortStrategyRegistry sortRegistry = new SortStrategyRegistry();
    ProductFilterSpecFactory specFactory = new ProductFilterSpecFactory();

    this.userService = new UserService(userRepository, session, passwordEncoder);
    this.addressService = new AddressService(userRepository, session);
    this.authService = new AuthService(userService, session, passwordEncoder);
    this.categoryService = new CategoryService(categoryRepository);
    this.productService = new ProductService(
        productRepository, categoryService, session, sortRegistry, specFactory);
    this.inventoryService = new InventoryService(
        productService, productRepository, stockChangeRepository, session);
    this.cartService = new CartService(cartRepository, productService, session);
    this.orderService = new OrderService(orderRepository, cartService, session);
    this.fulfillmentHandler = new OrderFulfillmentService(
        productService, productRepository, inventoryService, cartService, session);
    this.paymentService = new PaymentService(
        orderService, productService, fulfillmentHandler, transactionRepository,
        paymentGateway, session);
    this.reviewService = new ReviewService(
        reviewRepository, ratingRepository, productService, productRepository, orderService,
        session);
  }

  public CliDependencies toCliDependencies() {
    return new CliDependencies(
        getSessionReader(),
        authService,
        userService,
        addressService,
        getCategoryReader(),
        getProductCatalogReader(),
        getProductAdminOperations(),
        inventoryService,
        cartService,
        orderService,
        paymentService,
        reviewService,
        getSimulationControl());
  }

  public SessionReader getSessionReader() {
    return session;
  }

  public PaymentGateway getPaymentGateway() {
    return paymentGateway;
  }

  public Optional<GatewaySimulationControl> getSimulationControl() {
    return Optional.ofNullable(simulationControl);
  }

  public UserService getUserService() {
    return userService;
  }

  public AddressService getAddressService() {
    return addressService;
  }

  public AuthService getAuthService() {
    return authService;
  }

  public CategoryService getCategoryService() {
    return categoryService;
  }

  public CategoryReader getCategoryReader() {
    return categoryService;
  }

  public ProductService getProductService() {
    return productService;
  }

  public ProductCatalogReader getProductCatalogReader() {
    return productService;
  }

  public ProductAdminOperations getProductAdminOperations() {
    return productService;
  }

  public InventoryService getInventoryService() {
    return inventoryService;
  }

  public CartService getCartService() {
    return cartService;
  }

  public OrderService getOrderService() {
    return orderService;
  }

  public PaymentService getPaymentService() {
    return paymentService;
  }

  public ReviewService getReviewService() {
    return reviewService;
  }
}
