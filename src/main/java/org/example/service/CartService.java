package org.example.service;

import org.example.model.entity.Cart;
import org.example.model.entity.CartItem;
import org.example.model.entity.Product;
import org.example.model.entity.User;
import org.example.model.exception.BusinessRuleException;
import org.example.model.value.Quantity;
import org.example.repository.CartRepository;
import org.example.service.port.CartClearer;
import org.example.service.port.ProductCatalogReader;
import org.example.service.port.SessionReader;

public class CartService implements CartClearer {
  private final CartRepository cartRepository;
  private final ProductCatalogReader productCatalog;
  private final SessionReader session;

  public CartService(CartRepository cartRepository, ProductCatalogReader productCatalog,
      SessionReader session) {
    this.cartRepository = cartRepository;
    this.productCatalog = productCatalog;
    this.session = session;
  }

  public Cart addProduct(String productId, int rawQuantity) {
    User user = session.requireCustomer();
    Product product = productCatalog.requireById(productId);
    ensureAvailable(product);
    Quantity quantity = Quantity.of(rawQuantity);
    Cart cart = cartOf(user);
    int alreadyInCart = cart.findItem(productId)
        .map(item -> item.getQuantity().getValue())
        .orElse(0);
    ensureStockCovers(product, alreadyInCart + quantity.getValue());
    cart.addProduct(product, quantity);
    return cartRepository.save(cart);
  }

  public void checkCanAdd(String productId) {
    Product product = productCatalog.requireById(productId);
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
    return cartRepository.save(cart);
  }

  public Cart removeProduct(String productId) {
    Cart cart = viewCart();
    cart.removeProduct(productId);
    return cartRepository.save(cart);
  }

  @Override
  public Cart clearCart() {
    Cart cart = viewCart();
    cart.clear();
    return cartRepository.save(cart);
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
    return cartRepository.findByOwnerId(user.getId())
        .orElseGet(() -> cartRepository.save(new Cart(user.getId())));
  }
}
