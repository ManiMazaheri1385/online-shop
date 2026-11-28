package org.example.cli;

import org.example.model.exception.DomainException;

import java.util.List;

public abstract class Menu {
  protected final ConsoleIo io;

  protected Menu(ConsoleIo io) {
    this.io = io;
  }

  protected abstract String title();

  protected abstract List<MenuItem> items();

  protected String exitLabel() {
    return "Back";
  }

  public void run() {
    while (true) {
      List<MenuItem> items = items();
      show(items);
      int choice = io.readInt("Your choice");
      if (choice == 0) {
        return;
      }
      if (choice < 1 || choice > items.size()) {
        io.println("✗ Invalid choice.");
        continue;
      }
      execute(items.get(choice - 1).getAction());
    }
  }

  private void show(List<MenuItem> items) {
    io.println();
    io.println("═══ " + title() + " ═══");
    for (int i = 0; i < items.size(); i++) {
      io.println((i + 1) + ". " + items.get(i).getLabel());
    }
    io.println("0. " + exitLabel());
  }

  private void execute(Runnable action) {
    try {
      action.run();
    } catch (DomainException exception) {
      io.println("✗ " + exception.getMessage());
    }
  }
}
