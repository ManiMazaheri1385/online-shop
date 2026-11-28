package org.example.service.gateway;

import org.example.model.value.PaymentRequest;
import org.example.model.value.PaymentResult;

public interface PaymentGateway {
  PaymentResult process(PaymentRequest request);
}
