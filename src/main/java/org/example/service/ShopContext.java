package org.example.service;

import org.example.service.gateway.SimulatedPaymentGateway;

public class ShopContext {
  private final SessionContext session = new SessionContext();
  private final SimulatedPaymentGateway gateway = new SimulatedPaymentGateway();
  private final UserService userService;
  private final AuthService authService;
  private final CategoryService categoryService;
  private final ProductService productService;
  private final InventoryService inventoryService;
  private final CartService cartService;
  private final OrderService orderService;
  private final PaymentService paymentService;
  private final ReviewService reviewService;

  public ShopContext() {
    PasswordHasher hasher = new PasswordHasher();
    userService = new UserService(session, hasher);
    authService = new AuthService(userService, session, hasher);
    categoryService = new CategoryService();
    productService = new ProductService(categoryService, session);
    inventoryService = new InventoryService(productService, session);
    cartService = new CartService(productService, session);
    orderService = new OrderService(cartService, session);
    paymentService =
        new PaymentService(
            orderService, cartService, productService, inventoryService, gateway, session);
    reviewService = new ReviewService(productService, orderService, session);
  }

  public SessionContext getSession() {
    return session;
  }

  public SimulatedPaymentGateway getGateway() {
    return gateway;
  }

  public UserService getUserService() {
    return userService;
  }

  public AuthService getAuthService() {
    return authService;
  }

  public CategoryService getCategoryService() {
    return categoryService;
  }

  public ProductService getProductService() {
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
