package org.example;

import org.example.cli.CliApplication;
import org.example.cli.ConsoleIo;
import org.example.service.DataSeeder;
import org.example.service.ShopContext;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public final class Main {
  private Main() {
  }

  public static void main(String[] args) {
    PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
    ShopContext shop = new ShopContext();
    DataSeeder.seed(shop);
    new CliApplication(shop, new ConsoleIo(System.in, out)).start();
  }
}
