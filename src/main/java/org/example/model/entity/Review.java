package org.example.model.entity;

import org.example.model.IdGenerator;
import org.example.model.value.ReviewText;

import java.time.LocalDateTime;

public class Review {
  private final String id;
  private final String productId;
  private final String authorId;
  private final String authorName;
  private final ReviewText text;
  private final LocalDateTime createdAt;

  public Review(String productId, String authorId, String authorName, ReviewText text) {
    this.id = IdGenerator.next("REV");
    this.productId = productId;
    this.authorId = authorId;
    this.authorName = authorName;
    this.text = text;
    this.createdAt = LocalDateTime.now();
  }

  public String getPublicAuthorName() {
    return authorName.isEmpty() ? "***" : authorName.charAt(0) + "***";
  }

  public String getId() {
    return id;
  }

  public String getProductId() {
    return productId;
  }

  public String getAuthorId() {
    return authorId;
  }

  public ReviewText getText() {
    return text;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }
}
