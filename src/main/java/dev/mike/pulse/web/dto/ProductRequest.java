package dev.mike.pulse.web.dto;

import dev.mike.pulse.domain.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ProductRequest(
        @NotBlank @Size(max = 80) String name,
        @Positive int priceCents,
        @NotNull Category category) {
}
