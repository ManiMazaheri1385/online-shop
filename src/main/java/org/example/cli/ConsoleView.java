package org.example.cli;

import org.example.model.entity.Address;
import org.example.model.entity.Cart;
import org.example.model.entity.CartItem;
import org.example.model.entity.Category;
import org.example.model.entity.Order;
import org.example.model.value.OrderItem;
import org.example.model.entity.Product;
import org.example.model.entity.Review;
import org.example.model.entity.User;
import org.example.service.CategoryService;

import java.util.List;

public class ConsoleView {
  private final ConsoleIo io;
  private final CategoryService categoryService;

  public ConsoleView(ConsoleIo io, CategoryService categoryService) {
    this.io = io;
    this.categoryService = categoryService;
  }

  public void showProducts(List<Product> products) {
    if (products.isEmpty()) {
      io.println("No products found.");
      return;
    }
    for (Product p : products) {
      io.println(String.format("%s | %s | %s | %s | rating %.1f",
          p.getId(), p.getName(), p.getPrice(), stockText(p), p.getAverageRating()));
    }
  }

  private static String stockText(Product product) {
    return product.isInStock() ? "stock " + product.getStock() : "out of stock";
  }

  public void showProductDetails(Product p, List<Review> reviews) {
    io.println("Name: " + p.getName() + (p.isActive() ? "" : "  (inactive - cannot be bought)"));
    io.println("Description: " + p.getDescription());
    io.println("Brand: " + p.getBrand());
    io.println("Price: " + p.getPrice());
    io.println("Stock: " + p.getStock());
    io.println("Category: " + categoryService.requireById(p.getCategoryId()).getName());
    io.println(String.format("Rating: %.1f (%d votes)", p.getAverageRating(), p.getRatingCount()));
    String images = p.getImageUrls().isEmpty() ? "-" : String.join(", ", p.getImageUrls());
    io.println("Images: " + images);
    showReviews(reviews);
  }

  public void showReviews(List<Review> reviews) {
    if (reviews.isEmpty()) {
      io.println("There are no reviews yet.");
      return;
    }
    io.println("Customer reviews:");
    for (Review r : reviews) {
      io.println("  - " + r.getPublicAuthorName() + ": " + r.getText().getValue());
    }
  }

  public void showCategories(List<Category> categories) {
    if (categories.isEmpty()) {
      io.println("There are no active categories.");
      return;
    }
    categories.forEach(category -> io.println(category.getId() + " | " + category.getName()));
  }

  public void showCart(Cart cart) {
    if (cart.isEmpty()) {
      io.println("The cart is empty.");
      return;
    }
    for (CartItem item : cart.getItems()) {
      io.println(String.format("%s | %s | quantity %s | %s",
          item.getProduct().getId(), item.getProduct().getName(),
          item.getQuantity(), item.subtotal()));
    }
    io.println("Total: " + cart.totalAmount());
  }

  public void showOrders(List<Order> orders) {
    if (orders.isEmpty()) {
      io.println("There are no orders.");
      return;
    }
    orders.forEach(order -> io.println(String.format("%s | customer %s | %s | %s",
        order.getId(), order.getCustomerId(), order.getTotalAmount(),
        order.getStatus().getDisplayName())));
  }

  public void showOrderDetails(Order order) {
    io.println("Order " + order.getId() + " - status: " + order.getStatus().getDisplayName());
    for (OrderItem item : order.getItems()) {
      io.println(String.format("  %s × %s = %s",
          item.getProductName(), item.getQuantity(), item.subtotal()));
    }
    io.println("Final amount: " + order.getTotalAmount());
    String address = order.hasShippingAddress()
        ? describe(order.getShippingAddress())
        : "not chosen";
    io.println("Shipping address: " + address);
  }

  public void showAdminOrderDetails(Order order) {
    io.println("Customer: " + order.getCustomerId());
    showOrderDetails(order);
    io.println("Payment attempts: " + order.getPayments().size());
  }

  public void showAddresses(List<Address> addresses) {
    if (addresses.isEmpty()) {
      io.println("There are no addresses yet.");
      return;
    }
    addresses.forEach(address -> io.println(address.getId() + " | " + describe(address)));
  }

  private static String describe(Address a) {
    return String.format("%s%s - %s, %s, %s, postal code %s, recipient %s (%s)",
        a.getTitle(), a.isDefaultAddress() ? " [default]" : "", a.getCountry(), a.getCity(),
        a.getStreet(), a.getPostalCode(), a.getRecipientName(), a.getPhone());
  }

  public void showProfile(User user) {
    io.println("Name: " + (user.getFullName().isEmpty() ? "-" : user.getFullName()));
    io.println("Email: " + (user.getEmail() == null ? "-" : user.getEmail()));
    io.println("Mobile: " + (user.getPhone() == null ? "-" : user.getPhone()));
    io.println("Role: " + user.getRole().getDisplayName());
    io.println("(the password is never shown)");
  }

  public void showInventory(List<Product> products) {
    products.forEach(product -> io.println(String.format("%s | %s | stock %d%s",
        product.getId(), product.getName(), product.getStock(),
        product.isActive() ? "" : " | inactive")));
  }
}
