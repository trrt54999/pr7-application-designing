package org.application.designing.application;

import org.application.designing.domain.OrderStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderSummary(UUID id, OrderStatus status, BigDecimal totalAmount, int itemCount) {
}
