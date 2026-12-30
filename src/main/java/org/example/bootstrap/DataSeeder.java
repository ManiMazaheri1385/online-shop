package org.example.bootstrap;

import org.example.model.entity.Category;
import org.example.model.entity.Product;
import org.example.model.enums.UserRole;
import org.example.model.value.Money;

import java.util.List;

/**
 * Startup data initializer that populates the application's repositories through the service layer.
 */
public final class DataSeeder {
  public static final String ADMIN_LOGIN = "admin@shop.com";
  public static final String ADMIN_PASSWORD = "admin123";
  public static final String CUSTOMER_LOGIN = "customer@shop.com";
  public static final String CUSTOMER_PASSWORD = "pass1234";

  private DataSeeder() {
  }

  public static void seed(ShopContext shop) {
    shop.getUserService().registerWithRole(ADMIN_LOGIN, ADMIN_PASSWORD, UserRole.ADMIN);
    shop.getUserService().registerWithRole(CUSTOMER_LOGIN, CUSTOMER_PASSWORD, UserRole.CUSTOMER);
    Category laptops = shop.getCategoryService().addCategory("Laptops");
    Category phones = shop.getCategoryService().addCategory("Phones");
    Category accessories = shop.getCategoryService().addCategory("Accessories");
    addProduct(shop, "Asus VivoBook Laptop", "Asus", 38_000_000, 5, laptops);
    addProduct(shop, "Lenovo IdeaPad Laptop", "Lenovo", 27_500_000, 8, laptops);
    addProduct(shop, "Samsung Galaxy A54 Phone", "Samsung", 16_900_000, 12, phones);
    addProduct(shop, "Xiaomi Note 12 Phone", "Xiaomi", 9_800_000, 0, phones);
    addProduct(shop, "Logitech Wireless Mouse", "Logitech", 850_000, 40, accessories);
    addProduct(shop, "Sony Bluetooth Headphones", "Sony", 3_200_000, 15, accessories);
  }

  private static void addProduct(ShopContext shop, String name, String brand, long price,
      int stock, Category category) {
    shop.getProductService().register(new Product(name, name + " - " + brand, brand,
        Money.of(price), stock, category.getId(), List.of()));
  }
}
