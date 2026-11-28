package org.example.cli;

import org.example.model.entity.Product;
import org.example.model.enums.SortOption;
import org.example.model.exception.ValidationException;
import org.example.model.value.Money;
import org.example.model.value.ProductFilter;
import org.example.model.value.RatingScore;
import org.example.service.ShopContext;

import java.util.ArrayList;
import java.util.List;

public class CatalogMenu extends Menu {
  private final ShopContext shop;
  private final ConsoleView view;

  public CatalogMenu(ConsoleIo io, ShopContext shop, ConsoleView view) {
    super(io);
    this.shop = shop;
    this.view = view;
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
    // Admins manage products but cannot buy or review them.
    if (!shop.getSession().isAdminSignedIn()) {
      items.add(new MenuItem("Add a product to the cart", this::addToCart));
      items.add(new MenuItem("Write a review", this::addReview));
      items.add(new MenuItem("Rate a product", this::addRating));
    }
    items.add(new MenuItem("View the reviews of a product", this::showReviews));
    return items;
  }

  private void listProducts() {
    view.showProducts(shop.getProductService().listActiveProducts());
  }

  private void showDetails() {
    String id = io.readLine("Product id");
    Product product = shop.getProductService().requireById(id);
    view.showProductDetails(product, shop.getReviewService().listReviews(id));
  }

  private void search() {
    String query = io.readLine("Search text");
    List<Product> found = shop.getProductService().search(query);
    view.showProducts(found);
  }

  private void filter() {
    view.showCategories(shop.getCategoryService().listActive());
    String categoryId = io.readOptionalText("Category id");
    if (categoryId != null) {
      shop.getCategoryService().requireActiveById(categoryId);
    }
    Money min = toMoney(io.readOptionalLong("Minimum price"));
    Money max = toMoney(io.readOptionalLong("Maximum price"));
    ProductFilter.validatePriceRange(min, max);
    String brand = io.readOptionalText("Brand");
    Integer minRating = toRating(io.readOptionalLong("Minimum rating (1 to 5)"));
    Integer maxRating = toRating(io.readOptionalLong("Maximum rating (1 to 5)"));
    ProductFilter.validateRatingRange(minRating, maxRating);
    boolean inStock = io.askYesNo("Only products in stock?");
    ProductFilter filter =
        new ProductFilter(categoryId, min, max, brand, minRating, maxRating, inStock);
    view.showProducts(shop.getProductService().filter(filter));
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
      io.println((i + 1) + ". " + options[i].getDisplayName());
    }
    int choice = io.readInt("Sort option");
    if (choice < 1 || choice > options.length) {
      io.println("✗ Choose one of the listed options.");
      return;
    }
    List<Product> active = shop.getProductService().listActiveProducts();
    view.showProducts(shop.getProductService().sort(active, options[choice - 1]));
  }

  private void listCategories() {
    view.showCategories(shop.getCategoryService().listActive());
  }

  private void listCategoryProducts() {
    view.showCategories(shop.getCategoryService().listActive());
    String id = io.readLine("Category id");
    List<Product> products = shop.getProductService().listByCategory(id);
    if (products.isEmpty()) {
      io.println("There are no products in this category.");
      return;
    }
    view.showProducts(products);
  }

  private void addToCart() {
    shop.getSession().requireCustomer();
    String id = io.readLine("Product id");
    shop.getCartService().checkCanAdd(id);
    int quantity = io.readInt("Quantity");
    shop.getCartService().addProduct(id, quantity);
    io.println("✓ Product added to the cart.");
  }

  private void addReview() {
    shop.getSession().requireCustomer();
    String id = io.readLine("Product id");
    shop.getReviewService().checkCanReview(id);
    String text = io.readLine("Review text");
    shop.getReviewService().addReview(id, text);
    io.println("✓ Your review was saved.");
  }

  private void addRating() {
    shop.getSession().requireCustomer();
    String id = io.readLine("Product id");
    shop.getReviewService().checkCanReview(id);
    int score = io.readInt("Rating (1 to 5)");
    shop.getReviewService().rateProduct(id, score);
    io.println("✓ Your rating was saved.");
  }

  private void showReviews() {
    String id = io.readLine("Product id");
    view.showReviews(shop.getReviewService().listReviews(id));
  }
}
