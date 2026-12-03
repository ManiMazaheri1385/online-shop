package org.example.service;

import org.example.model.Preconditions;
import org.example.model.entity.Product;
import org.example.model.enums.SortOption;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;
import org.example.model.value.Money;
import org.example.model.value.ProductFilter;
import org.example.repository.ProductRepository;
import org.example.service.port.CategoryReader;
import org.example.service.port.ProductAdminOperations;
import org.example.service.port.ProductCatalogReader;
import org.example.service.port.SessionReader;
import org.example.service.strategy.ProductFilterSpecFactory;
import org.example.service.strategy.ProductSpecification;
import org.example.service.strategy.SortStrategyRegistry;

import java.util.List;
import java.util.stream.Collectors;

public class ProductService implements ProductCatalogReader, ProductAdminOperations {
  public static final int MAX_QUERY_LENGTH = 100;

  private final ProductRepository productRepository;
  private final CategoryReader categoryReader;
  private final SessionReader session;
  private final SortStrategyRegistry sortRegistry;
  private final ProductFilterSpecFactory specFactory;

  public ProductService(ProductRepository productRepository, CategoryReader categoryReader,
      SessionReader session, SortStrategyRegistry sortRegistry,
      ProductFilterSpecFactory specFactory) {
    this.productRepository = productRepository;
    this.categoryReader = categoryReader;
    this.session = session;
    this.sortRegistry = sortRegistry;
    this.specFactory = specFactory;
  }

  @Override
  public List<Product> listActiveProducts() {
    return selectBySpec(Product::isActive);
  }

  @Override
  public Product requireById(String productId) {
    return productRepository.findById(productId)
        .orElseThrow(() -> new NotFoundException("The product does not exist."));
  }

  @Override
  public List<Product> listByCategory(String categoryId) {
    categoryReader.requireActiveById(categoryId);
    return selectBySpec(((ProductSpecification) Product::isActive)
        .and(product -> product.getCategoryId().equals(categoryId)));
  }

  @Override
  public List<Product> search(String query) {
    String text = Preconditions.requireText(query, "Search text must not be blank.");
    if (text.length() > MAX_QUERY_LENGTH) {
      throw new ValidationException(
          "Search text must not be longer than " + MAX_QUERY_LENGTH + " characters.");
    }
    String needle = text.toLowerCase();
    return selectBySpec(((ProductSpecification) Product::isActive)
        .and(product -> matchesText(product, needle)));
  }

  private static boolean matchesText(Product product, String needle) {
    return product.getName().toLowerCase().contains(needle)
        || product.getBrand().toLowerCase().contains(needle)
        || product.getDescription().toLowerCase().contains(needle);
  }

  @Override
  public List<Product> filter(ProductFilter filter) {
    if (filter.getCategoryId() != null) {
      categoryReader.requireActiveById(filter.getCategoryId());
    }
    return selectBySpec(specFactory.fromFilter(filter));
  }

  @Override
  public List<Product> sort(List<Product> source, SortOption option) {
    return source.stream()
        .sorted(sortRegistry.resolve(option).comparator())
        .collect(Collectors.toList());
  }

  @Override
  public Product createProduct(String name, String description, String brand, long price,
      int stock, String categoryId, List<String> imageUrls) {
    session.requireAdmin();
    categoryReader.requireById(categoryId);
    return register(
        new Product(name, description, brand, Money.of(price), stock, categoryId, imageUrls));
  }

  public Product register(Product product) {
    return productRepository.save(product);
  }

  @Override
  public Product editProduct(String productId, String name, String description, String brand,
      long price, int stock, String categoryId) {
    session.requireAdmin();
    Product product = requireById(productId);
    categoryReader.requireById(categoryId);
    product.updateDetails(name, description, brand, Money.of(price), stock, categoryId);
    return productRepository.save(product);
  }

  @Override
  public void deactivateProduct(String productId) {
    session.requireAdmin();
    Product product = requireById(productId);
    product.deactivate();
    productRepository.save(product);
  }

  @Override
  public List<Product> listAllProducts() {
    session.requireAdmin();
    return productRepository.findAll();
  }

  private List<Product> selectBySpec(ProductSpecification specification) {
    return productRepository.findAll().stream()
        .filter(specification::isSatisfiedBy)
        .collect(Collectors.toList());
  }
}
