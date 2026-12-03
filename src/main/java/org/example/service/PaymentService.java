package org.example.service;

import org.example.model.entity.Order;
import org.example.model.entity.Payment;
import org.example.model.entity.Product;
import org.example.model.exception.BusinessRuleException;
import org.example.model.value.OrderItem;
import org.example.model.value.PaymentRequest;
import org.example.model.value.PaymentResult;
import org.example.repository.TransactionRepository;
import org.example.service.gateway.PaymentGateway;
import org.example.service.port.OrderFulfillmentHandler;
import org.example.service.port.ProductCatalogReader;
import org.example.service.port.SessionReader;

public class PaymentService {
  private final OrderService orderService;
  private final ProductCatalogReader productCatalog;
  private final OrderFulfillmentHandler fulfillmentHandler;
  private final TransactionRepository transactionRepository;
  private final PaymentGateway gateway;
  private final SessionReader session;

  public PaymentService(OrderService orderService, ProductCatalogReader productCatalog,
      OrderFulfillmentHandler fulfillmentHandler, TransactionRepository transactionRepository,
      PaymentGateway gateway, SessionReader session) {
    this.orderService = orderService;
    this.productCatalog = productCatalog;
    this.fulfillmentHandler = fulfillmentHandler;
    this.transactionRepository = transactionRepository;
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
      Product product = productCatalog.requireById(item.getProductId());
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
    if (transactionRepository.contains(result.getTransactionId())) {
      throw new BusinessRuleException("This successful payment was already recorded.");
    }
    try {
      ensureStockCovers(order);
    } catch (BusinessRuleException exception) {
      rejectPayment(order, payment, result);
      throw exception;
    }
    transactionRepository.record(result.getTransactionId());
    payment.markSuccessful(result.getTransactionId());
    order.markPaid();
    fulfillmentHandler.fulfill(order);
  }

  private void rejectPayment(Order order, Payment payment, PaymentResult result) {
    payment.markFailed(result.getTransactionId());
    order.markPaymentFailed();
  }
}
