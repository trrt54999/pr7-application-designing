package org.application.designing.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Order {
    private final UUID id = UUID.randomUUID();
    private final List<OrderItem> lines = new ArrayList<>();
    private OrderStatus orderStatus = OrderStatus.NEW;

    public void addItem(OrderItem item) {
        if (orderStatus != OrderStatus.NEW) {
            throw new IllegalStateException("Order is already paid!");
        }
        lines.add(item);
    }

    public void pay() {
        if (orderStatus != OrderStatus.NEW) {
            throw new IllegalStateException("Order is already payed!");
        }
        if (lines.isEmpty()) {
            throw new IllegalStateException("Order is empty!");
        }
        orderStatus = OrderStatus.PAID;
    }

    public Money totalPrice() {
        return lines.stream().map(OrderItem::total)
                .reduce(new Money(BigDecimal.ZERO), Money::add);
    }

    public UUID getId() {
        return id;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }
}
