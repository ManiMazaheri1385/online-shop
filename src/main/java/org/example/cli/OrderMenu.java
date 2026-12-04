package org.example.cli;

import org.example.model.entity.Order;
import org.example.model.entity.Payment;
import org.example.model.exception.DomainException;
import org.example.service.AddressService;
import org.example.service.OrderService;
import org.example.service.PaymentService;
import org.example.service.gateway.GatewaySimulationControl;

import java.util.List;
import java.util.Optional;

public class OrderMenu extends Menu {
  private final OrderService orderService;
  private final PaymentService paymentService;
  private final AddressService addressService;
  private final Optional<GatewaySimulationControl> simulationControl;
  private final OrderView orderView;
  private final AccountView accountView;

  public OrderMenu(ConsoleReader reader, ConsoleWriter writer, OrderService orderService,
      PaymentService paymentService, AddressService addressService,
      Optional<GatewaySimulationControl> simulationControl,
      OrderView orderView, AccountView accountView) {
    super(reader, writer);
    this.orderService = orderService;
    this.paymentService = paymentService;
    this.addressService = addressService;
    this.simulationControl = simulationControl;
    this.orderView = orderView;
    this.accountView = accountView;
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
    orderView.showOrders(orderService.listMyOrders());
  }

  private void checkout() {
    Order order = orderService.startCheckout();
    writer.println("✓ Order " + order.getId() + " created.");
    try {
      chooseAddress(order.getId());
    } catch (DomainException exception) {
      writer.println("The order was kept; you can choose its address when you pay it.");
      throw exception;
    }
    writer.println("Final amount of the order: " + orderService.getFinalAmount(order.getId()));
    if (reader.askYesNo("Pay now?")) {
      pay(order.getId());
    }
  }

  private void chooseAddress(String orderId) {
    accountView.showAddresses(addressService.listAddresses());
    String addressId = reader.readLine("Shipping address id");
    orderService.chooseShippingAddress(orderId, addressId);
  }

  private void payExistingOrder() {
    String orderId = reader.readLine("Order id");
    paymentService.checkCanBePaid(orderId);
    if (!orderService.getMyOrder(orderId).hasShippingAddress()) {
      chooseAddress(orderId);
    }
    pay(orderId);
  }

  private void pay(String orderId) {
    simulationControl.ifPresent(control -> {
      boolean success = reader.askYesNo("Gateway simulation: should the payment succeed?");
      control.setNextPaymentSucceeds(success);
    });
    Payment payment = paymentService.payOrder(orderId);
    writer.println(payment.isSuccessful()
        ? "✓ Payment succeeded. Transaction id: " + payment.getTransactionId()
        : "✗ Payment failed; the order is still unpaid.");
  }

  private void showOrderDetails() {
    String orderId = reader.readLine("Order id");
    orderView.showOrderDetails(orderService.getMyOrder(orderId));
  }
}
