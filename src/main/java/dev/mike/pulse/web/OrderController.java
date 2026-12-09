package dev.mike.pulse.web;

import dev.mike.pulse.domain.OrderStatus;
import dev.mike.pulse.service.OrderService;
import dev.mike.pulse.web.dto.CreateOrderRequest;
import dev.mike.pulse.web.dto.OrderResponse;
import dev.mike.pulse.web.dto.StatusChangeRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "Orders")
@SecurityRequirement(name = "basicAuth")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Create an order for a table")
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest req) {
        OrderResponse body = OrderResponse.from(service.create(req));
        return ResponseEntity.created(URI.create("/api/v1/orders/" + body.id())).body(body);
    }

    @GetMapping
    @Operation(summary = "List orders by status")
    public List<OrderResponse> byStatus(@RequestParam(defaultValue = "PENDING") OrderStatus status) {
        return service.byStatus(status).stream().map(OrderResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one order")
    public OrderResponse get(@PathVariable Long id) {
        return OrderResponse.from(service.get(id));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Advance the order status (409 if the transition is not allowed)")
    public OrderResponse changeStatus(@PathVariable Long id, @Valid @RequestBody StatusChangeRequest req) {
        return OrderResponse.from(service.changeStatus(id, req.status()));
    }
}
