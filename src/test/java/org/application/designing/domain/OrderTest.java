package org.application.designing.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderTest {

    private static Money money(String amount) {
        return new Money(new BigDecimal(amount));
    }

    private static Order orderWithItems() {
        var order = new Order();
        order.addItem(new OrderItem("Clean Architecture", 1, money("450")));
        order.addItem(new OrderItem("Domain-Driven Design", 2, money("620")));
        return order;
    }

    @Test
    void payChangesStatusToPaid() {
        var order = orderWithItems();
        order.pay();
        assertEquals(OrderStatus.PAID, order.getOrderStatus());
    }

    @Test
    void cannotPayEmptyOrder() {
        var order = new Order();
        assertThrows(IllegalStateException.class, order::pay);
        assertEquals(OrderStatus.NEW, order.getOrderStatus());
    }
}
