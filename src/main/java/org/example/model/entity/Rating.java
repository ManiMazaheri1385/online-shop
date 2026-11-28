package org.example.model.entity;

import org.example.model.IdGenerator;
import org.example.model.value.RatingScore;

public class Rating {
  private final String id;
  private final String productId;
  private final String userId;
  private RatingScore score;

  public Rating(String productId, String userId, RatingScore score) {
    this.id = IdGenerator.next("RAT");
    this.productId = productId;
    this.userId = userId;
    this.score = score;
  }

  public void changeScore(RatingScore newScore) {
    this.score = newScore;
  }

  public String getId() {
    return id;
  }

  public String getProductId() {
    return productId;
  }

  public String getUserId() {
    return userId;
  }

  public RatingScore getScore() {
    return score;
  }
}
