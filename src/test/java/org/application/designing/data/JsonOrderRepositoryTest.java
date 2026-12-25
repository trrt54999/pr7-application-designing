package org.application.designing.data;

import org.application.designing.domain.Money;
import org.application.designing.domain.Order;
import org.application.designing.domain.OrderItem;
import org.application.designing.domain.OrderStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonOrderRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void savesAndRestoresOrderFromJson() {
        var repo = new JsonOrderRepositoryImpl(tempDir.resolve("orders.json").toFile());
        var order = new Order();
        order.addItem(new OrderItem("Clean Architecture", 2, new Money(new BigDecimal("450"))));
        order.pay();

        repo.save(order);

        var loaded = repo.findById(order.getId());
        assertTrue(loaded.isPresent());
        assertEquals(OrderStatus.PAID, loaded.get().getOrderStatus());
        assertEquals(new BigDecimal("900"), loaded.get().totalPrice().amount());
    }

    @Test
    void findAllReturnsFlatSummariesWithoutLoadingAggregates() {
        var repo = new JsonOrderRepositoryImpl(tempDir.resolve("orders.json").toFile());
        var order = new Order();
        order.addItem(new OrderItem("Domain-Driven Design", 1, new Money(new BigDecimal("620"))));
        order.addItem(new OrderItem("Refactoring", 1, new Money(new BigDecimal("540"))));
        repo.save(order);

        var summaries = repo.findAll();

        assertEquals(1, summaries.size());
        var summary = summaries.getFirst();
        assertEquals(order.getId(), summary.id());
        assertEquals(OrderStatus.NEW, summary.status());
        assertEquals(new BigDecimal("1160"), summary.totalAmount());
        assertEquals(2, summary.itemCount());
    }
}
