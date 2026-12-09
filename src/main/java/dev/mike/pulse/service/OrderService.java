package dev.mike.pulse.service;

import dev.mike.pulse.domain.Order;
import dev.mike.pulse.domain.OrderStatus;
import dev.mike.pulse.domain.Product;
import dev.mike.pulse.error.BusinessRuleException;
import dev.mike.pulse.error.NotFoundException;
import dev.mike.pulse.repository.OrderRepository;
import dev.mike.pulse.repository.ProductRepository;
import dev.mike.pulse.web.dto.CreateOrderRequest;
import dev.mike.pulse.web.dto.OrderItemRequest;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orders;
    private final ProductRepository products;

    public OrderService(OrderRepository orders, ProductRepository products) {
        this.orders = orders;
        this.products = products;
    }

    @Transactional
    public Order create(CreateOrderRequest req) {
        Order order = new Order(req.tableNumber());
        for (OrderItemRequest item : req.items()) {
            Product product = products.findById(item.productId())
                    .orElseThrow(() -> new NotFoundException("Product", item.productId()));
            if (!product.isActive()) {
                throw new BusinessRuleException("Product %d is not available".formatted(product.getId()));
            }
            order.addItem(product, item.quantity());
        }
        return orders.save(order);
    }

    public Order get(Long id) {
        return orders.findWithItemsById(id).orElseThrow(() -> new NotFoundException("Order", id));
    }

    public List<Order> byStatus(OrderStatus status) {
        return orders.findByStatusOrderByCreatedAtAsc(status);
    }

    @Transactional
    public Order changeStatus(Long id, OrderStatus target) {
        Order order = get(id);
        order.changeStatus(target); // throws InvalidTransitionException → 409
        return order;
    }
}
