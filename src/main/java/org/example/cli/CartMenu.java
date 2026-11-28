package org.example.cli;

import org.example.service.ShopContext;

import java.util.List;

public class CartMenu extends Menu {
  private final ShopContext shop;
  private final ConsoleView view;

  public CartMenu(ConsoleIo io, ShopContext shop, ConsoleView view) {
    super(io);
    this.shop = shop;
    this.view = view;
  }

  @Override
  protected String title() {
    return "Shopping cart";
  }

  @Override
  protected List<MenuItem> items() {
    return List.of(
        new MenuItem("View cart", () -> view.showCart(shop.getCartService().viewCart())),
        new MenuItem("Change the quantity of a product", this::changeQuantity),
        new MenuItem("Remove a product from the cart", this::removeProduct),
        new MenuItem("Empty the cart", this::clearCart));
  }

  private void changeQuantity() {
    String id = io.readLine("Product id");
    shop.getCartService().requireItemInCart(id);
    int quantity = io.readInt("New quantity");
    view.showCart(shop.getCartService().changeQuantity(id, quantity));
  }

  private void removeProduct() {
    String id = io.readLine("Product id");
    view.showCart(shop.getCartService().removeProduct(id));
  }

  private void clearCart() {
    if (io.askYesNo("Remove all products from the cart?")) {
      shop.getCartService().clearCart();
      io.println("✓ The cart is empty.");
    }
  }
}
