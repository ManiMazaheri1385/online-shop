package org.example.cli;

import org.example.service.CartService;

import java.util.List;

public class CartMenu extends Menu {
  private final CartService cartService;
  private final OrderView orderView;

  public CartMenu(ConsoleReader reader, ConsoleWriter writer, CartService cartService,
      OrderView orderView) {
    super(reader, writer);
    this.cartService = cartService;
    this.orderView = orderView;
  }

  @Override
  protected String title() {
    return "Shopping cart";
  }

  @Override
  protected List<MenuItem> items() {
    return List.of(
        new MenuItem("View cart", () -> orderView.showCart(cartService.viewCart())),
        new MenuItem("Change the quantity of a product", this::changeQuantity),
        new MenuItem("Remove a product from the cart", this::removeProduct),
        new MenuItem("Empty the cart", this::clearCart));
  }

  private void changeQuantity() {
    String id = reader.readLine("Product id");
    cartService.requireItemInCart(id);
    int quantity = reader.readInt("New quantity");
    orderView.showCart(cartService.changeQuantity(id, quantity));
  }

  private void removeProduct() {
    String id = reader.readLine("Product id");
    orderView.showCart(cartService.removeProduct(id));
  }

  private void clearCart() {
    if (reader.askYesNo("Remove all products from the cart?")) {
      cartService.clearCart();
      writer.println("✓ The cart is empty.");
    }
  }
}
