package org.application.designing.domain;

import java.math.BigDecimal;

public record Money(BigDecimal amount) {
    public Money {
        if (amount.signum() < 0) throw new IllegalArgumentException("Amount is negative!");
    }
    public Money add(Money payment) {
        return new Money(amount.add(payment.amount));
    }
}
