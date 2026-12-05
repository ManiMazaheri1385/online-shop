package org.example.cli;

import org.example.model.entity.Product;
import org.example.model.enums.SortOption;
import org.example.model.exception.ValidationException;
import org.example.model.value.Money;
import org.example.model.value.ProductFilter;
import org.example.model.value.RatingScore;
import org.example.service.CartService;
import org.example.service.ReviewService;
import org.example.service.port.CategoryReader;
import org.example.service.port.ProductCatalogReader;
import org.example.service.port.SessionReader;

import java.util.ArrayList;
import java.util.List;

public class CatalogMenu extends Menu {
  private final ProductCatalogReader productCatalog;
  private final CategoryReader categoryReader;
  private final CartService cartService;
  private final ReviewService reviewService;
  private final SessionReader session;
  private final CatalogView catalogView;

  public CatalogMenu(ConsoleReader reader, ConsoleWriter writer,
      ProductCatalogReader productCatalog, CategoryReader categoryReader,
      CartService cartService, ReviewService reviewService,
      SessionReader session, CatalogView catalogView) {
    super(reader, writer);
    this.productCatalog = productCatalog;
    this.categoryReader = categoryReader;
    this.cartService = cartService;
    this.reviewService = reviewService;
    this.session = session;
    this.catalogView = catalogView;
  }

  @Override
  protected String title() {
    return "Products and categories";
  }

  @Override
  protected List<MenuItem> items() {
    List<MenuItem> items = new ArrayList<>();
    items.add(new MenuItem("View products", this::listProducts));
    items.add(new MenuItem("View product details", this::showDetails));
    items.add(new MenuItem("Search products", this::search));
    items.add(new MenuItem("Filter products", this::filter));
    items.add(new MenuItem("Sort products", this::sort));
    items.add(new MenuItem("View categories", this::listCategories));
    items.add(new MenuItem("View the products of a category", this::listCategoryProducts));
    if (!session.isAdminSignedIn()) {
      items.add(new MenuItem("Add a product to the cart", this::addToCart));
      items.add(new MenuItem("Write a review", this::addReview));
      items.add(new MenuItem("Rate a product", this::addRating));
    }
    items.add(new MenuItem("View the reviews of a product", this::showReviews));
    return items;
  }

  private void listProducts() {
    catalogView.showProducts(productCatalog.listActiveProducts());
  }

  private void showDetails() {
    String id = reader.readLine("Product id");
    Product product = productCatalog.requireById(id);
    catalogView.showProductDetails(product, reviewService.listReviews(id));
  }

  private void search() {
    String query = reader.readLine("Search text");
    catalogView.showProducts(productCatalog.search(query));
  }

  private void filter() {
    catalogView.showCategories(categoryReader.listActive());
    String categoryId = reader.readOptionalText("Category id");
    if (categoryId != null) {
      categoryReader.requireActiveById(categoryId);
    }
    Money min = toMoney(reader.readOptionalLong("Minimum price"));
    Money max = toMoney(reader.readOptionalLong("Maximum price"));
    ProductFilter.validatePriceRange(min, max);
    String brand = reader.readOptionalText("Brand");
    Integer minRating = toRating(reader.readOptionalLong("Minimum rating (1 to 5)"));
    Integer maxRating = toRating(reader.readOptionalLong("Maximum rating (1 to 5)"));
    ProductFilter.validateRatingRange(minRating, maxRating);
    boolean inStock = reader.askYesNo("Only products in stock?");
    ProductFilter filter =
        new ProductFilter(categoryId, min, max, brand, minRating, maxRating, inStock);
    catalogView.showProducts(productCatalog.filter(filter));
  }

  private static Money toMoney(Long amount) {
    return amount == null ? null : Money.of(amount);
  }

  private static Integer toRating(Long number) {
    if (number == null) {
      return null;
    }
    if (number < RatingScore.MIN || number > RatingScore.MAX) {
      throw new ValidationException(
          "A rating must be between " + RatingScore.MIN + " and " + RatingScore.MAX + ".");
    }
    return number.intValue();
  }

  private void sort() {
    SortOption[] options = SortOption.values();
    for (int i = 0; i < options.length; i++) {
      writer.println((i + 1) + ". " + options[i].getDisplayName());
    }
    int choice = reader.readInt("Sort option");
    if (choice < 1 || choice > options.length) {
      writer.println("✗ Choose one of the listed options.");
      return;
    }
    List<Product> active = productCatalog.listActiveProducts();
    catalogView.showProducts(productCatalog.sort(active, options[choice - 1]));
  }

  private void listCategories() {
    catalogView.showCategories(categoryReader.listActive());
  }

  private void listCategoryProducts() {
    catalogView.showCategories(categoryReader.listActive());
    String id = reader.readLine("Category id");
    List<Product> products = productCatalog.listByCategory(id);
    if (products.isEmpty()) {
      writer.println("There are no products in this category.");
      return;
    }
    catalogView.showProducts(products);
  }

  private void addToCart() {
    session.requireCustomer();
    String id = reader.readLine("Product id");
    cartService.checkCanAdd(id);
    int quantity = reader.readInt("Quantity");
    cartService.addProduct(id, quantity);
    writer.println("✓ Product added to the cart.");
  }

  private void addReview() {
    session.requireCustomer();
    String id = reader.readLine("Product id");
    reviewService.checkCanReview(id);
    String text = reader.readLine("Review text");
    reviewService.addReview(id, text);
    writer.println("✓ Your review was saved.");
  }

  private void addRating() {
    session.requireCustomer();
    String id = reader.readLine("Product id");
    reviewService.checkCanReview(id);
    int score = reader.readInt("Rating (1 to 5)");
    reviewService.rateProduct(id, score);
    writer.println("✓ Your rating was saved.");
  }

  private void showReviews() {
    String id = reader.readLine("Product id");
    catalogView.showReviews(reviewService.listReviews(id));
  }
}
