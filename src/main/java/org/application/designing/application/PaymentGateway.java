package org.application.designing.application;

import org.application.designing.domain.Money;

import java.util.UUID;

public interface PaymentGateway {
    boolean chargeMoney(UUID orderId, Money amount);
}
