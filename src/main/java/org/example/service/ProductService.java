package org.example.service;

import org.example.model.Preconditions;
import org.example.model.entity.Product;
import org.example.model.enums.SortOption;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;
import org.example.model.value.Money;
import org.example.model.value.ProductFilter;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class ProductService {
  public static final int MAX_QUERY_LENGTH = 100;

  private final Map<String, Product> products = new LinkedHashMap<>();
  private final CategoryService categoryService;
  private final SessionContext session;

  public ProductService(CategoryService categoryService, SessionContext session) {
    this.categoryService = categoryService;
    this.session = session;
  }

  public List<Product> listActiveProducts() {
    return selectActive(product -> true);
  }

  public Product requireById(String productId) {
    Product product = products.get(productId);
    if (product == null) {
      throw new NotFoundException("The product does not exist.");
    }
    return product;
  }

  public List<Product> listByCategory(String categoryId) {
    categoryService.requireActiveById(categoryId);
    return selectActive(product -> product.getCategoryId().equals(categoryId));
  }

  public List<Product> search(String query) {
    String text = Preconditions.requireText(query, "Search text must not be blank.");
    if (text.length() > MAX_QUERY_LENGTH) {
      throw new ValidationException(
          "Search text must not be longer than " + MAX_QUERY_LENGTH + " characters.");
    }
    String needle = text.toLowerCase();
    return selectActive(product -> matchesText(product, needle));
  }

  private static boolean matchesText(Product product, String needle) {
    return product.getName().toLowerCase().contains(needle)
        || product.getBrand().toLowerCase().contains(needle)
        || product.getDescription().toLowerCase().contains(needle);
  }

  public List<Product> filter(ProductFilter filter) {
    if (filter.getCategoryId() != null) {
      categoryService.requireActiveById(filter.getCategoryId());
    }
    return selectActive(product -> satisfies(product, filter));
  }

  private static boolean satisfies(Product product, ProductFilter filter) {
    return matchesCategory(product, filter) && matchesPrice(product, filter)
        && matchesBrand(product, filter) && matchesRating(product, filter)
        && (!filter.isInStockOnly() || product.isInStock());
  }

  private static boolean matchesCategory(Product product, ProductFilter filter) {
    return filter.getCategoryId() == null || filter.getCategoryId().equals(product.getCategoryId());
  }

  private static boolean matchesPrice(Product product, ProductFilter filter) {
    Money price = product.getPrice();
    return (filter.getMinPrice() == null || price.compareTo(filter.getMinPrice()) >= 0)
        && (filter.getMaxPrice() == null || price.compareTo(filter.getMaxPrice()) <= 0);
  }

  private static boolean matchesBrand(Product product, ProductFilter filter) {
    return filter.getBrand() == null || filter.getBrand().equalsIgnoreCase(product.getBrand());
  }

  private static boolean matchesRating(Product product, ProductFilter filter) {
    double average = product.getAverageRating();
    return (filter.getMinRating() == null || average >= filter.getMinRating())
        && (filter.getMaxRating() == null || average <= filter.getMaxRating());
  }

  public List<Product> sort(List<Product> source, SortOption option) {
    return source.stream().sorted(comparatorFor(option)).collect(Collectors.toList());
  }

  private static Comparator<Product> comparatorFor(SortOption option) {
    return switch (option) {
      case CHEAPEST -> Comparator.comparing(Product::getPrice);
      case MOST_EXPENSIVE -> Comparator.comparing(Product::getPrice).reversed();
      case NEWEST -> Comparator.comparing(Product::getCreatedAt).reversed();
      case MOST_POPULAR -> Comparator.comparingInt(Product::getPurchaseCount).reversed();
      case HIGHEST_RATED -> Comparator.comparingDouble(Product::getAverageRating).reversed();
    };
  }

  public Product createProduct(String name, String description, String brand, long price,
      int stock, String categoryId, List<String> imageUrls) {
    session.requireAdmin();
    categoryService.requireById(categoryId);
    return register(
        new Product(name, description, brand, Money.of(price), stock, categoryId, imageUrls));
  }

  public Product register(Product product) {
    products.put(product.getId(), product);
    return product;
  }

  public Product editProduct(String productId, String name, String description, String brand,
      long price, int stock, String categoryId) {
    session.requireAdmin();
    Product product = requireById(productId);
    categoryService.requireById(categoryId);
    product.updateDetails(name, description, brand, Money.of(price), stock, categoryId);
    return product;
  }

  public void deactivateProduct(String productId) {
    session.requireAdmin();
    // Deactivate rather than delete so historical orders and receipts can still reference the product.
    requireById(productId).deactivate();
  }

  public List<Product> listAllProducts() {
    session.requireAdmin();
    return List.copyOf(products.values());
  }

  private List<Product> selectActive(Predicate<Product> condition) {
    return products.values().stream()
        .filter(Product::isActive)
        .filter(condition)
        .collect(Collectors.toList());
  }
}
