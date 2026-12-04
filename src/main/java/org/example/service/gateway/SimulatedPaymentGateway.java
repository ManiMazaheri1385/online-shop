package org.example.service.gateway;

import org.example.model.IdGenerator;
import org.example.model.value.Money;
import org.example.model.value.PaymentRequest;
import org.example.model.value.PaymentResult;

public class SimulatedPaymentGateway implements PaymentGateway, GatewaySimulationControl {
  private boolean nextPaymentSucceeds = true;

  @Override
  public void setNextPaymentSucceeds(boolean succeeds) {
    this.nextPaymentSucceeds = succeeds;
  }

  @Override
  public PaymentResult process(PaymentRequest request) {
    String transactionId = IdGenerator.next("TX");
    Money paid = nextPaymentSucceeds ? request.getAmount() : Money.ZERO;
    return new PaymentResult(transactionId, nextPaymentSucceeds, paid);
  }
}
