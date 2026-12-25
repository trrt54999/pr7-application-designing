package org.application.designing.application;

import org.application.designing.domain.Order;
import org.application.designing.domain.OrderItem;
import org.application.designing.domain.OrderStatus;

import java.util.List;
import java.util.UUID;

public class OrderService {
    private final OrderRepository orderRepository;
    private final Notifier notifier;
    private final PaymentGateway paymentGateway;

    public OrderService(OrderRepository orderRepository, Notifier notifier,
                        PaymentGateway paymentGateway) {
        this.orderRepository = orderRepository;
        this.notifier = notifier;
        this.paymentGateway = paymentGateway;
    }

    public UUID placeOrder(List<OrderItem> orderItems) {
        if (orderItems.isEmpty()) {
            throw new IllegalArgumentException("Order is empty!");
        }

        var order = new Order();

        for (OrderItem orderItem : orderItems) {
            order.addItem(orderItem);
        }

        orderRepository.save(order);
        return order.getId();
    }

    public void payOrder(UUID orderId) {
        var order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

        if (order.getOrderStatus() != OrderStatus.NEW) {
            throw new IllegalStateException("Order is already paid!");
        }
        
        if (!paymentGateway.chargeMoney(order.getId(), order.totalPrice())) {
            throw new IllegalStateException("Payment declined for order: " + orderId);
        }

        order.pay();
        orderRepository.save(order);
        notifier.sendMessage(order.getId(), "Order paid! Total: " + order.totalPrice().amount());
    }
}
