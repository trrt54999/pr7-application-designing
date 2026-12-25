package org.application.designing.data;

import org.application.designing.application.PaymentGateway;
import org.application.designing.domain.Money;

import java.util.UUID;

public class PaymentGatewayImpl implements PaymentGateway {

    @Override
    public boolean chargeMoney(UUID orderId, Money amount) {
        return true;
    }
}
