package org.application.designing.domain;

import java.math.BigDecimal;

public record Money(BigDecimal amount) {
    public Money add(Money payment) {
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Amount is negative!");
        }
        return new Money(amount.add(payment.amount));
    }
}
