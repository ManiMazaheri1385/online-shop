package org.example;

import org.example.bootstrap.DataSeeder;
import org.example.bootstrap.ShopContext;
import org.example.cli.CliApplication;
import org.example.cli.ConsoleIo;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public final class Main {
  private Main() {
  }

  public static void main(String[] args) {
    PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
    ShopContext shop = new ShopContext();
    DataSeeder.seed(shop);
    new CliApplication(shop.toCliDependencies(), new ConsoleIo(System.in, out)).start();
  }
}
