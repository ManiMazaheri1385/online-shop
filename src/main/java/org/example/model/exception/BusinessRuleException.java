package org.example.model.exception;

public class BusinessRuleException extends DomainException {
  private static final long serialVersionUID = 1L;

  public BusinessRuleException(String message) {
    super(message);
  }
}
