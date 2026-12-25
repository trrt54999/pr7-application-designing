package org.application.designing.presentation;

import org.application.designing.application.Notifier;
import org.application.designing.application.OrderQueries;
import org.application.designing.application.OrderService;
import org.application.designing.application.PaymentGateway;
import org.application.designing.data.JsonOrderRepositoryImpl;
import org.application.designing.data.NotifierImpl;
import org.application.designing.data.PaymentGatewayImpl;
import org.application.designing.domain.Money;
import org.application.designing.domain.OrderItem;

import java.math.BigDecimal;
import java.util.List;

public class Main {

    private static final JsonOrderRepositoryImpl jsonOrderRepository = new JsonOrderRepositoryImpl();
    private static final OrderQueries orderQueries = jsonOrderRepository;
    private static final Notifier notifier = new NotifierImpl();
    private static final PaymentGateway paymentGateway = new PaymentGatewayImpl();
    private static final OrderService orderService = new OrderService(
            jsonOrderRepository, notifier, paymentGateway);

    static void main(String[] args) {
        var orderOne = List.of(
                new OrderItem("Clean Architecture", 1, new Money(new BigDecimal("450"))),
                new OrderItem("Domain-Driven Design", 2, new Money(new BigDecimal("620"))));
        var orderTwo = List.of(
                new OrderItem("Refactoring", 1, new Money(new BigDecimal("540"))),
                new OrderItem("Clean Code (eBook)", 1, new Money(new BigDecimal("320"))));

        var orderOneId = orderService.placeOrder(orderOne);
        var orderTwoId = orderService.placeOrder(orderTwo);

        System.out.println("Order 1 placed: " + orderOneId);
        System.out.println("Order 2 placed: " + orderTwoId);

        orderService.payOrder(orderOneId);
        orderService.payOrder(orderTwoId);

        System.out.println("Order summaries (CQRS-lite):");
        orderQueries.findAll().forEach(System.out::println);
    }
}
