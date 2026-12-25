package org.application.designing.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Order {
    private final UUID id;
    private final List<OrderItem> lines;
    private OrderStatus orderStatus;

    public Order() {
        this.id = UUID.randomUUID();
        this.lines = new ArrayList<>();
        this.orderStatus = OrderStatus.NEW;
    }

    private Order(UUID id, List<OrderItem> lines, OrderStatus orderStatus) {
        this.id = id;
        this.lines = new ArrayList<>(lines);
        this.orderStatus = orderStatus;
    }

    public static Order rehydrate(UUID id, List<OrderItem> lines, OrderStatus status) {
        return new Order(id, lines, status);
    }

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

    public List<OrderItem> getLines() {
        return List.copyOf(lines);
    }
}
