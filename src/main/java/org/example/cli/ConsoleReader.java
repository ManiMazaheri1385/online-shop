package org.example.cli;

public interface ConsoleReader {
  String readLine(String prompt);

  int readInt(String prompt);

  long readLong(String prompt);

  String readOptionalText(String prompt);

  Long readOptionalLong(String prompt);

  boolean askYesNo(String question);
}
