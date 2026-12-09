package dev.mike.pulse.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import dev.mike.pulse.domain.Category;
import dev.mike.pulse.domain.InvalidTransitionException;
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
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock OrderRepository orders;
    @Mock ProductRepository products;
    @InjectMocks OrderService service;

    Product lomo;

    @BeforeEach
    void setUp() {
        lomo = new Product("Lomo saltado", 3600, Category.MAIN);
        ReflectionTestUtils.setField(lomo, "id", 1L);
    }

    @Test
    void createsOrderAndComputesTotal() {
        when(products.findById(1L)).thenReturn(Optional.of(lomo));
        when(orders.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order order = service.create(new CreateOrderRequest(4, List.of(new OrderItemRequest(1L, 2))));

        assertThat(order.getTableNumber()).isEqualTo(4);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(order.getTotalCents()).isEqualTo(7200);
    }

    @Test
    void unknownProductIsNotFound() {
        when(products.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(new CreateOrderRequest(1, List.of(new OrderItemRequest(99L, 1)))))
                .isInstanceOf(NotFoundException.class);
        verify(orders, never()).save(any());
    }

    @Test
    void inactiveProductIsRejected() {
        lomo.deactivate();
        when(products.findById(1L)).thenReturn(Optional.of(lomo));

        assertThatThrownBy(() -> service.create(new CreateOrderRequest(1, List.of(new OrderItemRequest(1L, 1)))))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void illegalTransitionBubblesUp() {
        Order order = new Order(2);
        when(orders.findWithItemsById(5L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service.changeStatus(5L, OrderStatus.SERVED))
                .isInstanceOf(InvalidTransitionException.class);
    }
}
