package dev.mike.pulse.web;

import dev.mike.pulse.service.ProductService;
import dev.mike.pulse.web.dto.ProductRequest;
import dev.mike.pulse.web.dto.ProductResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/products")
@Tag(name = "Products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List active products (public)")
    public List<ProductResponse> list() {
        return service.listActive().stream().map(ProductResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one product (public)")
    public ProductResponse get(@PathVariable Long id) {
        return ProductResponse.from(service.get(id));
    }

    @PostMapping
    @Operation(summary = "Create a product", security = @SecurityRequirement(name = "basicAuth"))
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest req) {
        ProductResponse body = ProductResponse.from(service.create(req));
        return ResponseEntity.created(URI.create("/api/v1/products/" + body.id())).body(body);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deactivate a product (soft delete)", security = @SecurityRequirement(name = "basicAuth"))
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        service.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
