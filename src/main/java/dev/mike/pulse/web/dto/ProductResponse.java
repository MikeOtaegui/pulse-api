package dev.mike.pulse.web.dto;

import dev.mike.pulse.domain.Category;
import dev.mike.pulse.domain.Product;

public record ProductResponse(Long id, String name, int priceCents, Category category, boolean active) {

    public static ProductResponse from(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getPriceCents(), p.getCategory(), p.isActive());
    }
}
