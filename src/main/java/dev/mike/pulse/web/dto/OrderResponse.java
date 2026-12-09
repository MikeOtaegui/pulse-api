package dev.mike.pulse.web.dto;

import dev.mike.pulse.domain.Order;
import dev.mike.pulse.domain.OrderItem;
import dev.mike.pulse.domain.OrderStatus;
import java.time.Instant;
import java.util.List;

public record OrderResponse(Long id, int tableNumber, OrderStatus status, int totalCents, Instant createdAt, List<Item> items) {

    public record Item(Long productId, String name, int quantity, int unitPriceCents) {
        static Item from(OrderItem i) {
            return new Item(i.getProduct().getId(), i.getProduct().getName(), i.getQuantity(), i.getUnitPriceCents());
        }
    }

    public static OrderResponse from(Order o) {
        return new OrderResponse(o.getId(), o.getTableNumber(), o.getStatus(), o.getTotalCents(), o.getCreatedAt(),
                o.getItems().stream().map(Item::from).toList());
    }
}
