package org.application.designing.application;

import org.application.designing.data.MemoryOrderRepositoryImpl;
import org.application.designing.domain.Money;
import org.application.designing.domain.OrderItem;
import org.application.designing.domain.OrderStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class OrderServiceTest {

    private static class RecordingNotifier implements Notifier {
        final List<String> messages = new ArrayList<>();

        @Override
        public void sendMessage(UUID orderId, String message) {
            messages.add(orderId + ": " + message);
        }
    }

    @Test
    void placeOrderSavesOrder() {
        var repository = new MemoryOrderRepositoryImpl();
        var notifier = new RecordingNotifier();
        PaymentGateway gateway = (orderId, amount) -> true;
        var service = new OrderService(repository, notifier, gateway);
        var item = new OrderItem("Clean Architecture", 2, new Money(new BigDecimal("450")));

        var id = service.placeOrder(List.of(item));

        assertTrue(repository.findById(id).isPresent());
    }

    @Test
    void payOrderMarksOrderAsPaidAndSendsNotification() {
        var repository = new MemoryOrderRepositoryImpl();
        var notifier = new RecordingNotifier();
        PaymentGateway approvingGateway = (orderId, amount) -> true;
        var service = new OrderService(repository, notifier, approvingGateway);
        var id = service.placeOrder(List.of(
                new OrderItem("Domain-Driven Design", 1, new Money(new BigDecimal("620")))));

        service.payOrder(id);

        var savedOrder = repository.findById(id).orElseThrow();
        assertEquals(OrderStatus.PAID, savedOrder.getOrderStatus());
        assertEquals(1, notifier.messages.size());
    }

    @Test
    void declinedPaymentKeepsOrderNewAndSendsNoNotification() {
        var repository = new MemoryOrderRepositoryImpl();
        var notifier = new RecordingNotifier();
        PaymentGateway decliningGateway = (orderId, amount) -> false;
        var service = new OrderService(repository, notifier, decliningGateway);
        var id = service.placeOrder(List.of(
                new OrderItem("Refactoring", 1, new Money(new BigDecimal("540")))));

        assertThrows(IllegalStateException.class, () -> service.payOrder(id));

        var savedOrder = repository.findById(id).orElseThrow();
        assertEquals(OrderStatus.NEW, savedOrder.getOrderStatus());
        assertTrue(notifier.messages.isEmpty());
    }
}
