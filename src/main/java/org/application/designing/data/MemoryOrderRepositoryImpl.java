package org.application.designing.data;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.application.designing.application.OrderRepository;
import org.application.designing.domain.Order;

public class MemoryOrderRepositoryImpl implements OrderRepository {

    private final Map<UUID, Order> db = new HashMap<>();

    @Override
    public void save(Order order) {
        db.put(order.getId(), order);
    }

    @Override
    public Optional<Order> findById(UUID id) {
        return Optional.ofNullable(db.get(id));
    }
}
