package dev.mike.pulse.web.dto;

import dev.mike.pulse.domain.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record StatusChangeRequest(@NotNull OrderStatus status) {
}
