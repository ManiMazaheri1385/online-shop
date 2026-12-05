package org.example.cli;

import org.example.model.exception.DomainException;

import java.util.List;

public abstract class Menu {
  protected final ConsoleReader reader;
  protected final ConsoleWriter writer;

  protected Menu(ConsoleReader reader, ConsoleWriter writer) {
    this.reader = reader;
    this.writer = writer;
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
      int choice = reader.readInt("Your choice");
      if (choice == 0) {
        return;
      }
      if (choice < 1 || choice > items.size()) {
        writer.println("✗ Invalid choice.");
        continue;
      }
      execute(items.get(choice - 1).getAction());
    }
  }

  private void show(List<MenuItem> items) {
    writer.println();
    writer.println("═══ " + title() + " ═══");
    for (int i = 0; i < items.size(); i++) {
      writer.println((i + 1) + ". " + items.get(i).getLabel());
    }
    writer.println("0. " + exitLabel());
  }

  private void execute(Runnable action) {
    try {
      action.run();
    } catch (DomainException exception) {
      writer.println("✗ " + exception.getMessage());
    }
  }
}
