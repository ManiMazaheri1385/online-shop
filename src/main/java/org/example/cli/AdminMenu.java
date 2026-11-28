package org.example.cli;

import org.example.model.entity.Order;
import org.example.model.entity.Product;
import org.example.model.entity.StockChange;
import org.example.model.enums.OrderStatus;
import org.example.model.value.Money;
import org.example.service.ShopContext;

import java.util.List;

public class AdminMenu extends Menu {
  private final ShopContext shop;
  private final ConsoleView view;

  public AdminMenu(ConsoleIo io, ShopContext shop, ConsoleView view) {
    super(io);
    this.shop = shop;
    this.view = view;
  }

  @Override
  protected String title() {
    return "Admin panel";
  }

  @Override
  protected List<MenuItem> items() {
    return List.of(
        new MenuItem("Create product", this::createProduct),
        new MenuItem("Edit product", this::editProduct),
        new MenuItem("Deactivate product", this::deactivateProduct),
        new MenuItem("View inventory", this::showInventory),
        new MenuItem("Change the stock of a product", this::changeStock),
        new MenuItem("View all orders", this::listOrders),
        new MenuItem("View the details of an order", this::showOrderDetails));
  }

  private void showInventory() {
    view.showInventory(shop.getInventoryService().viewInventory());
  }

  private void createProduct() {
    view.showCategories(shop.getCategoryService().listActive());
    String categoryId = io.readLine("Category id");
    shop.getCategoryService().requireById(categoryId);
    String name = Product.requireName(io.readLine("Product name"));
    String description = io.readLine("Description");
    String brand = io.readLine("Brand");
    long price = Money.of(io.readLong("Price (Toman)")).getAmount();
    int stock = Product.requireStock(io.readInt("Initial stock"));
    shop.getProductService()
        .createProduct(name, description, brand, price, stock, categoryId, List.of());
    io.println("✓ The new product is now visible in the shop.");
  }

  private void editProduct() {
    String id = io.readLine("Product id");
    shop.getProductService().requireById(id);
    view.showCategories(shop.getCategoryService().listActive());
    String categoryId = io.readLine("Category id");
    shop.getCategoryService().requireById(categoryId);
    String name = Product.requireName(io.readLine("Product name"));
    String description = io.readLine("Description");
    String brand = io.readLine("Brand");
    long price = Money.of(io.readLong("Price (Toman)")).getAmount();
    int stock = Product.requireStock(io.readInt("Stock"));
    shop.getProductService().editProduct(id, name, description, brand, price, stock, categoryId);
    io.println("✓ Product details updated.");
  }

  private void deactivateProduct() {
    String id = io.readLine("Product id");
    shop.getProductService().deactivateProduct(id);
    io.println("✓ Product deactivated; earlier orders keep their data.");
  }

  private void changeStock() {
    String id = io.readLine("Product id");
    shop.getProductService().requireById(id);
    int delta = io.readInt("Change (positive = add, negative = remove)");
    StockChange change = shop.getInventoryService().changeStock(id, delta);
    io.println("✓ Change recorded; new stock: " + change.getResultingStock());
  }

  private void listOrders() {
    String text = io.readOptionalText("Status filter (PENDING_PAYMENT / PAID / PAYMENT_FAILED)");
    OrderStatus status = text == null ? null : parseStatus(text);
    view.showOrders(shop.getOrderService().listAllOrders(status));
  }

  private void showOrderDetails() {
    List<Order> orders = shop.getOrderService().listAllOrders(null);
    view.showOrders(orders);
    if (orders.isEmpty()) {
      return;
    }
    String orderId = io.readLine("Order id");
    view.showAdminOrderDetails(shop.getOrderService().getOrderAsAdmin(orderId));
  }

  private OrderStatus parseStatus(String text) {
    try {
      return OrderStatus.valueOf(text.toUpperCase());
    } catch (IllegalArgumentException ignored) {
      io.println("✗ Unknown status; showing all orders.");
      return null;
    }
  }
}
