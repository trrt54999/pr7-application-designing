package org.application.designing.data;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.application.designing.application.OrderQueries;
import org.application.designing.application.OrderRepository;
import org.application.designing.application.OrderSummary;
import org.application.designing.domain.Order;
import org.application.designing.domain.OrderItem;
import org.application.designing.domain.OrderStatus;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JsonOrderRepositoryImpl implements OrderRepository, OrderQueries {
    private static final String DEFAULT_PATH = "orders.json";

    private final ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);
    private final File ordersDataBase;

    public JsonOrderRepositoryImpl() {
        this(new File(DEFAULT_PATH));
    }

    public JsonOrderRepositoryImpl(File ordersDataBase) {
        this.ordersDataBase = ordersDataBase;
    }

    @Override
    public void save(Order order) {
        try {
            List<OrderRecord> records = readAllRecords();
            records.removeIf(existing -> existing.id().equals(order.getId()));
            records.add(new OrderRecord(order.getId(), order.getLines(), order.getOrderStatus()));

            mapper.writeValue(ordersDataBase, records);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save order to JSON", e);
        }
    }

    @Override
    public Optional<Order> findById(UUID id) {
        try {
            return readAllRecords().stream()
                    .filter(record -> record.id().equals(id))
                    .findFirst()
                    .map(record -> Order.rehydrate(record.id(), record.lines(), record.status()));
        } catch (IOException e) {
            throw new RuntimeException("Failed to read orders from JSON", e);
        }
    }

    @Override
    public List<OrderSummary> findAll() {
        try {
            return readAllRecords().stream()
                    .map(record -> new OrderSummary(
                            record.id(),
                            record.status(),
                            record.lines().stream()
                                    .map(item -> item.total().amount())
                                    .reduce(BigDecimal.ZERO, BigDecimal::add),
                            record.lines().size()
                    ))
                    .toList();
        } catch (IOException e) {
            throw new RuntimeException("Failed to read order summaries from JSON", e);
        }
    }

    private List<OrderRecord> readAllRecords() throws IOException {
        if (!ordersDataBase.exists() || ordersDataBase.length() == 0) {
            return new ArrayList<>();
        }
        return mapper.readValue(ordersDataBase, new TypeReference<List<OrderRecord>>() {
        });
    }

    private record OrderRecord(UUID id, List<OrderItem> lines, OrderStatus status) {
    }
}
