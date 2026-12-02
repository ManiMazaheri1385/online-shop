package org.example.service.port;

import org.example.model.entity.Order;

public interface OrderFulfillmentHandler {
  void fulfill(Order order);
}
