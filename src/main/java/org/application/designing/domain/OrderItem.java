package org.application.designing.domain;

import java.math.BigDecimal;

public record OrderItem(String product, int quantity, Money price) {
    public OrderItem {
        if (quantity < 1 || quantity > 10) {
            throw new IllegalArgumentException("Quantity must be from 1 to 10!");
        }
    }

    public Money total() {
        return new Money(price.amount().multiply(BigDecimal.valueOf(quantity)));
    }
}
