package org.example.cli;

import org.example.model.entity.Order;
import org.example.model.entity.Payment;
import org.example.model.exception.DomainException;
import org.example.service.ShopContext;

import java.util.List;

public class OrderMenu extends Menu {
  private final ShopContext shop;
  private final ConsoleView view;

  public OrderMenu(ConsoleIo io, ShopContext shop, ConsoleView view) {
    super(io);
    this.shop = shop;
    this.view = view;
  }

  @Override
  protected String title() {
    return "Orders and payment";
  }

  @Override
  protected List<MenuItem> items() {
    return List.of(
        new MenuItem("Check out the cart", this::checkout),
        new MenuItem("Pay an order", this::payExistingOrder),
        new MenuItem("View my orders", this::showMyOrders),
        new MenuItem("View the details of an order", this::showOrderDetails));
  }

  private void showMyOrders() {
    view.showOrders(shop.getOrderService().listMyOrders());
  }

  private void checkout() {
    Order order = shop.getOrderService().startCheckout();
    io.println("✓ Order " + order.getId() + " created.");
    try {
      chooseAddress(order.getId());
    } catch (DomainException exception) {
      io.println("The order was kept; you can choose its address when you pay it.");
      throw exception;
    }
    io.println("Final amount of the order: "
        + shop.getOrderService().getFinalAmount(order.getId()));
    if (io.askYesNo("Pay now?")) {
      pay(order.getId());
    }
  }

  private void chooseAddress(String orderId) {
    view.showAddresses(shop.getUserService().listAddresses());
    String addressId = io.readLine("Shipping address id");
    shop.getOrderService().chooseShippingAddress(orderId, addressId);
  }

  private void payExistingOrder() {
    String orderId = io.readLine("Order id");
    shop.getPaymentService().checkCanBePaid(orderId);
    if (!shop.getOrderService().getMyOrder(orderId).hasShippingAddress()) {
      chooseAddress(orderId);
    }
    pay(orderId);
  }

  private void pay(String orderId) {
    boolean success = io.askYesNo("Gateway simulation: should the payment succeed?");
    shop.getGateway().setNextPaymentSucceeds(success);
    Payment payment = shop.getPaymentService().payOrder(orderId);
    io.println(payment.isSuccessful()
        ? "✓ Payment succeeded. Transaction id: " + payment.getTransactionId()
        : "✗ Payment failed; the order is still unpaid.");
  }

  private void showOrderDetails() {
    String orderId = io.readLine("Order id");
    view.showOrderDetails(shop.getOrderService().getMyOrder(orderId));
  }
}
