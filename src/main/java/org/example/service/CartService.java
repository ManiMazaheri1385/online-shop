package org.example.service;

import org.example.model.entity.Cart;
import org.example.model.entity.CartItem;
import org.example.model.entity.Product;
import org.example.model.entity.User;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.NotFoundException;
import org.example.model.value.Quantity;

import java.util.LinkedHashMap;
import java.util.Map;

public class CartService {
  private final Map<String, Cart> cartsByOwner = new LinkedHashMap<>();
  private final ProductService productService;
  private final SessionContext session;

  public CartService(ProductService productService, SessionContext session) {
    this.productService = productService;
    this.session = session;
  }

  public Cart addProduct(String productId, int rawQuantity) {
    User user = session.requireCustomer();
    Product product = productService.requireById(productId);
    ensureAvailable(product);
    Quantity quantity = Quantity.of(rawQuantity);
    Cart cart = cartOf(user);
    int alreadyInCart = cart.findItem(productId)
        .map(item -> item.getQuantity().getValue())
        .orElse(0);
    // Repeated adds of the same product must be summed so total quantity does not exceed available stock.
    ensureStockCovers(product, alreadyInCart + quantity.getValue());
    cart.addProduct(product, quantity);
    return cart;
  }

  public void checkCanAdd(String productId) {
    Product product = productService.requireById(productId);
    ensureAvailable(product);
  }

  public void requireItemInCart(String productId) {
    if (viewCart().findItem(productId).isEmpty()) {
      throw new BusinessRuleException("The product must be in the cart.");
    }
  }

  public Cart viewCart() {
    return cartOf(session.requireCustomer());
  }

  public Cart changeQuantity(String productId, int rawQuantity) {
    Cart cart = viewCart();
    Quantity quantity = Quantity.of(rawQuantity);
    CartItem item = cart.findItem(productId)
        .orElseThrow(() -> new BusinessRuleException("The product must be in the cart."));
    ensureAvailable(item.getProduct());
    ensureStockCovers(item.getProduct(), quantity.getValue());
    cart.changeQuantity(productId, quantity);
    return cart;
  }

  public Cart removeProduct(String productId) {
    Cart cart = viewCart();
    cart.removeProduct(productId);
    return cart;
  }

  public Cart clearCart() {
    Cart cart = viewCart();
    cart.clear();
    return cart;
  }

  private void ensureAvailable(Product product) {
    if (!product.isActive()) {
      throw new BusinessRuleException(
          "Product '" + product.getName() + "' is inactive and cannot be purchased.");
    }
    if (product.getStock() <= 0) {
      throw new BusinessRuleException("Product '" + product.getName() + "' is out of stock.");
    }
  }

  private void ensureStockCovers(Product product, int wantedQuantity) {
    if (!product.canSupply(wantedQuantity)) {
      throw new BusinessRuleException(
          "Only " + product.getStock() + " item(s) available for '" + product.getName() + "'.");
    }
  }

  private Cart cartOf(User user) {
    return cartsByOwner.computeIfAbsent(user.getId(), Cart::new);
  }
}
