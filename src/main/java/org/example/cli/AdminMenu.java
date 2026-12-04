package org.example.cli;

import org.example.model.entity.Order;
import org.example.model.entity.Product;
import org.example.model.entity.StockChange;
import org.example.model.enums.OrderStatus;
import org.example.model.value.Money;
import org.example.service.InventoryService;
import org.example.service.OrderService;
import org.example.service.port.CategoryReader;
import org.example.service.port.ProductAdminOperations;

import java.util.List;

public class AdminMenu extends Menu {
  private final ProductAdminOperations productAdmin;
  private final CategoryReader categoryReader;
  private final InventoryService inventoryService;
  private final OrderService orderService;
  private final CatalogView catalogView;
  private final OrderView orderView;

  public AdminMenu(ConsoleReader reader, ConsoleWriter writer,
      ProductAdminOperations productAdmin, CategoryReader categoryReader,
      InventoryService inventoryService, OrderService orderService,
      CatalogView catalogView, OrderView orderView) {
    super(reader, writer);
    this.productAdmin = productAdmin;
    this.categoryReader = categoryReader;
    this.inventoryService = inventoryService;
    this.orderService = orderService;
    this.catalogView = catalogView;
    this.orderView = orderView;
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
    catalogView.showInventory(inventoryService.viewInventory());
  }

  private void createProduct() {
    catalogView.showCategories(categoryReader.listActive());
    String categoryId = reader.readLine("Category id");
    categoryReader.requireById(categoryId);
    String name = Product.requireName(reader.readLine("Product name"));
    String description = reader.readLine("Description");
    String brand = reader.readLine("Brand");
    long price = Money.of(reader.readLong("Price (Toman)")).getAmount();
    int stock = Product.requireStock(reader.readInt("Initial stock"));
    productAdmin.createProduct(name, description, brand, price, stock, categoryId, List.of());
    writer.println("✓ The new product is now visible in the shop.");
  }

  private void editProduct() {
    String id = reader.readLine("Product id");
    productAdmin.requireById(id);
    catalogView.showCategories(categoryReader.listActive());
    String categoryId = reader.readLine("Category id");
    categoryReader.requireById(categoryId);
    String name = Product.requireName(reader.readLine("Product name"));
    String description = reader.readLine("Description");
    String brand = reader.readLine("Brand");
    long price = Money.of(reader.readLong("Price (Toman)")).getAmount();
    int stock = Product.requireStock(reader.readInt("Stock"));
    productAdmin.editProduct(id, name, description, brand, price, stock, categoryId);
    writer.println("✓ Product details updated.");
  }

  private void deactivateProduct() {
    String id = reader.readLine("Product id");
    productAdmin.deactivateProduct(id);
    writer.println("✓ Product deactivated; earlier orders keep their data.");
  }

  private void changeStock() {
    String id = reader.readLine("Product id");
    productAdmin.requireById(id);
    int delta = reader.readInt("Change (positive = add, negative = remove)");
    StockChange change = inventoryService.changeStock(id, delta);
    writer.println("✓ Change recorded; new stock: " + change.getResultingStock());
  }

  private void listOrders() {
    String text = reader.readOptionalText("Status filter (PENDING_PAYMENT / PAID / PAYMENT_FAILED)");
    OrderStatus status = text == null ? null : parseStatus(text);
    orderView.showOrders(orderService.listAllOrders(status));
  }

  private void showOrderDetails() {
    List<Order> orders = orderService.listAllOrders(null);
    orderView.showOrders(orders);
    if (orders.isEmpty()) {
      return;
    }
    String orderId = reader.readLine("Order id");
    orderView.showAdminOrderDetails(orderService.getOrderAsAdmin(orderId));
  }

  private OrderStatus parseStatus(String text) {
    try {
      return OrderStatus.valueOf(text.toUpperCase());
    } catch (IllegalArgumentException ignored) {
      writer.println("✗ Unknown status; showing all orders.");
      return null;
    }
  }
}
