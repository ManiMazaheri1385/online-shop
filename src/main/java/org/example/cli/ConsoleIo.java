package org.example.cli;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ConsoleIo {
  private final Scanner scanner;
  private final PrintStream out;

  public ConsoleIo(InputStream in, PrintStream out) {
    this.scanner = new Scanner(in, StandardCharsets.UTF_8);
    this.out = out;
  }

  public void println(String text) {
    out.println(text);
  }

  public void println() {
    out.println();
  }

  public String readLine(String prompt) {
    out.print(prompt + ": ");
    out.flush();
    if (!scanner.hasNextLine()) {
      throw new InputEndedException();
    }
    return scanner.nextLine().trim();
  }

  public int readInt(String prompt) {
    while (true) {
      String text = readLine(prompt);
      try {
        return Integer.parseInt(text);
      } catch (NumberFormatException ignored) {
        println("✗ Please enter a whole number.");
      }
    }
  }

  public long readLong(String prompt) {
    while (true) {
      String text = readLine(prompt);
      try {
        return Long.parseLong(text);
      } catch (NumberFormatException ignored) {
        println("✗ Please enter a whole number.");
      }
    }
  }

  public String readOptionalText(String prompt) {
    String text = readLine(prompt + " (optional)");
    return text.isEmpty() ? null : text;
  }

  public Long readOptionalLong(String prompt) {
    String text = readOptionalText(prompt);
    return text == null ? null : parseOrNull(text);
  }

  private Long parseOrNull(String text) {
    try {
      return Long.parseLong(text);
    } catch (NumberFormatException ignored) {
      println("✗ The number was not valid and was ignored.");
      return null;
    }
  }

  public boolean askYesNo(String question) {
    String answer = readLine(question + " [y/n]");
    return answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes");
  }
}
