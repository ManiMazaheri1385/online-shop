package org.example.cli;

public class InputEndedException extends RuntimeException {
  private static final long serialVersionUID = 1L;

  public InputEndedException() {
    super("input ended");
  }
}
