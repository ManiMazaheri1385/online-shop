package org.example.cli;

import org.example.model.entity.User;
import org.example.service.ShopContext;

import java.util.ArrayList;
import java.util.List;

public class CliApplication extends Menu {
  private final ShopContext shop;
  private final AuthActions auth;
  private final CatalogMenu catalogMenu;
  private final CartMenu cartMenu;
  private final OrderMenu orderMenu;
  private final ProfileMenu profileMenu;
  private final AdminMenu adminMenu;

  public CliApplication(ShopContext shop, ConsoleIo io) {
    super(io);
    ConsoleView view = new ConsoleView(io, shop.getCategoryService());
    this.shop = shop;
    this.auth = new AuthActions(io, shop.getAuthService());
    this.catalogMenu = new CatalogMenu(io, shop, view);
    this.cartMenu = new CartMenu(io, shop, view);
    this.orderMenu = new OrderMenu(io, shop, view);
    this.profileMenu = new ProfileMenu(io, shop, view);
    this.adminMenu = new AdminMenu(io, shop, view);
  }

  @Override
  protected String title() {
    return "Online shop" + shop.getSession().getCurrentUser()
        .map(user -> " - " + user.getDisplayName()).orElse("");
  }

  @Override
  protected String exitLabel() {
    return "Exit";
  }

  @Override
  protected List<MenuItem> items() {
    List<MenuItem> items = new ArrayList<>();
    items.add(new MenuItem("Products and categories", catalogMenu::run));
    shop.getSession().getCurrentUser().ifPresentOrElse(
        user -> addSignedInItems(items, user), () -> addGuestItems(items));
    return items;
  }

  private void addGuestItems(List<MenuItem> items) {
    items.add(new MenuItem("Sign up", auth::register));
    items.add(new MenuItem("Sign in", auth::login));
    items.add(new MenuItem("Forgot password", auth::recoverPassword));
  }

  private void addSignedInItems(List<MenuItem> items, User user) {
    if (user.isAdmin()) {
      items.add(new MenuItem("Profile", profileMenu::run));
      items.add(new MenuItem("Admin panel", adminMenu::run));
    } else {
      items.add(new MenuItem("Shopping cart", cartMenu::run));
      items.add(new MenuItem("Orders and payment", orderMenu::run));
      items.add(new MenuItem("Profile and addresses", profileMenu::run));
    }
    items.add(new MenuItem("Sign out", auth::logout));
  }

  @Override
  public void run() {
    io.println("Welcome to the online shop.");
    try {
      super.run();
    } catch (InputEndedException ignored) {
      io.println();
    }
    io.println("Goodbye!");
  }
}
