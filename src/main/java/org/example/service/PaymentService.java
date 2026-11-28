package org.example.service;

import org.example.model.entity.Order;
import org.example.model.value.OrderItem;
import org.example.model.entity.Payment;
import org.example.model.entity.Product;
import org.example.model.entity.User;
import org.example.model.exception.BusinessRuleException;
import org.example.model.value.PaymentRequest;
import org.example.model.value.PaymentResult;
import org.example.service.gateway.PaymentGateway;

import java.util.HashSet;
import java.util.Set;

public class PaymentService {
  private final OrderService orderService;
  private final CartService cartService;
  private final ProductService productService;
  private final InventoryService inventoryService;
  private final PaymentGateway gateway;
  private final SessionContext session;
  private final Set<String> recordedTransactions = new HashSet<>();

  public PaymentService(OrderService orderService, CartService cartService,
      ProductService productService, InventoryService inventoryService, PaymentGateway gateway,
      SessionContext session) {
    this.orderService = orderService;
    this.cartService = cartService;
    this.productService = productService;
    this.inventoryService = inventoryService;
    this.gateway = gateway;
    this.session = session;
  }

  public Payment payOrder(String orderId) {
    session.requireCustomer();
    Order order = orderService.getMyOrder(orderId);
    ensureReadyForPayment(order);
    ensureStockCovers(order);
    Payment payment = new Payment(order.getId(), order.getTotalAmount());
    order.addPayment(payment);
    PaymentRequest request = new PaymentRequest(order.getId(), order.getTotalAmount());
    PaymentResult result = gateway.process(request);
    confirmPayment(order, payment, result);
    return payment;
  }

  public void checkCanBePaid(String orderId) {
    session.requireCustomer();
    Order order = orderService.getMyOrder(orderId);
    ensureNotPaid(order);
    ensureStockCovers(order);
  }

  private void ensureNotPaid(Order order) {
    if (order.isPaid()) {
      throw new BusinessRuleException("A paid order must not be paid again.");
    }
  }

  private void ensureReadyForPayment(Order order) {
    ensureNotPaid(order);
    if (!order.hasShippingAddress()) {
      throw new BusinessRuleException("Choose the shipping address of the order first.");
    }
  }

  private void ensureStockCovers(Order order) {
    for (OrderItem item : order.getItems()) {
      Product product = productService.requireById(item.getProductId());
      if (!product.isPurchasable() || !product.canSupply(item.getQuantity().getValue())) {
        throw new BusinessRuleException(
            "Product '" + product.getName()
                + "' is no longer available in the requested quantity.");
      }
    }
  }

  public void confirmPayment(Order order, Payment payment, PaymentResult result) {
    if (!result.isConfirmed()) {
      rejectPayment(order, payment, result);
      return;
    }
    if (!result.getPaidAmount().equals(order.getTotalAmount())) {
      rejectPayment(order, payment, result);
      throw new BusinessRuleException("The paid amount must equal the order amount.");
    }
    // Payment gateways may resend transaction responses. Idempotency check prevents duplicate fulfillment.
    if (recordedTransactions.contains(result.getTransactionId())) {
      throw new BusinessRuleException("This successful payment was already recorded.");
    }
    // Re-verify stock because inventory may have been sold to others while this user was paying.
    try {
      ensureStockCovers(order);
    } catch (BusinessRuleException exception) {
      rejectPayment(order, payment, result);
      throw exception;
    }
    recordedTransactions.add(result.getTransactionId());
    payment.markSuccessful(result.getTransactionId());
    order.markPaid();
    finishPurchase(order);
  }

  private void rejectPayment(Order order, Payment payment, PaymentResult result) {
    payment.markFailed(result.getTransactionId());
    order.markPaymentFailed();
  }

  private void finishPurchase(Order order) {
    for (OrderItem item : order.getItems()) {
      Product product = productService.requireById(item.getProductId());
      inventoryService.recordSale(
          item.getProductId(), item.getQuantity().getValue(), order.getId());
      product.recordPurchase(item.getQuantity().getValue());
    }
    User customer = session.requireLoggedIn();
    if (order.isOwnedBy(customer.getId())) {
      cartService.clearCart();
    }
  }
}
