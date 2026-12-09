package dev.mike.pulse.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record CreateOrderRequest(
        @Min(1) @Max(50) int tableNumber,
        @NotEmpty @Valid List<OrderItemRequest> items) {
}
