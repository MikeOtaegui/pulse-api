package dev.mike.pulse.service;

import dev.mike.pulse.domain.Product;
import dev.mike.pulse.error.NotFoundException;
import dev.mike.pulse.repository.ProductRepository;
import dev.mike.pulse.web.dto.ProductRequest;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository products;

    public ProductService(ProductRepository products) {
        this.products = products;
    }

    public List<Product> listActive() {
        return products.findByActiveTrueOrderByNameAsc();
    }

    public Product get(Long id) {
        return products.findById(id).orElseThrow(() -> new NotFoundException("Product", id));
    }

    @Transactional
    public Product create(ProductRequest req) {
        return products.save(new Product(req.name().trim(), req.priceCents(), req.category()));
    }

    @Transactional
    public void deactivate(Long id) {
        get(id).deactivate();
    }
}
