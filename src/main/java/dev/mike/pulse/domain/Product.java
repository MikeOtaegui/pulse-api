package dev.mike.pulse.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(name = "price_cents", nullable = false)
    private int priceCents;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Category category;

    @Column(nullable = false)
    private boolean active = true;

    protected Product() {
        // for JPA
    }

    public Product(String name, int priceCents, Category category) {
        this.name = name;
        this.priceCents = priceCents;
        this.category = category;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public int getPriceCents() { return priceCents; }
    public Category getCategory() { return category; }
    public boolean isActive() { return active; }

    public void deactivate() { this.active = false; }
}
