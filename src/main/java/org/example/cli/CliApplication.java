package org.example.cli;

import org.example.model.entity.User;
import org.example.service.port.SessionReader;

import java.util.ArrayList;
import java.util.List;

public class CliApplication extends Menu {
  private final SessionReader session;
  private final AuthActions auth;
  private final Menu catalogMenu;
  private final Menu cartMenu;
  private final Menu orderMenu;
  private final Menu profileMenu;
  private final Menu adminMenu;

  public CliApplication(CliDependencies deps, ConsoleIo io) {
    super(io, io);
    CatalogView catalogView = new CatalogView(io, deps.categoryReader());
    OrderView orderView = new OrderView(io);
    AccountView accountView = new AccountView(io);

    this.session = deps.sessionReader();
    this.auth = new AuthActions(io, io, deps.authService());
    this.catalogMenu = new CatalogMenu(
        io, io, deps.productCatalogReader(), deps.categoryReader(),
        deps.cartService(), deps.reviewService(), session, catalogView);
    this.cartMenu = new CartMenu(io, io, deps.cartService(), orderView);
    this.orderMenu = new OrderMenu(
        io, io, deps.orderService(), deps.paymentService(), deps.addressService(),
        deps.simulationControl(), orderView, accountView);
    this.profileMenu = new ProfileMenu(
        io, io, deps.userService(), deps.addressService(), session, accountView);
    this.adminMenu = new AdminMenu(
        io, io, deps.productAdminOperations(), deps.categoryReader(),
        deps.inventoryService(), deps.orderService(), catalogView, orderView);
  }

  @Override
  protected String title() {
    return "Online shop" + session.getCurrentUser()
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
    session.getCurrentUser().ifPresentOrElse(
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

  public void start() {
    writer.println("Welcome to the online shop.");
    try {
      run();
    } catch (InputEndedException ignored) {
      writer.println();
    }
    writer.println("Goodbye!");
  }
}
