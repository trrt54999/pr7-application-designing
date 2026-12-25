package org.application.designing.application;

import org.application.designing.domain.Order;

import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {
    void save (Order order);
    Optional<Order> findById(UUID id);
}
