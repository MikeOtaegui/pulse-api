package dev.mike.pulse.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OrderStatusTest {

    @ParameterizedTest
    @CsvSource({
            "PENDING,PREPARING,true", "PENDING,CANCELLED,true", "PENDING,SERVED,false",
            "PREPARING,READY,true", "READY,SERVED,true", "SERVED,PAID,true",
            "PAID,CANCELLED,false", "CANCELLED,PENDING,false", "READY,PENDING,false"
    })
    void transitions(OrderStatus from, OrderStatus to, boolean allowed) {
        assertThat(from.canTransitionTo(to)).isEqualTo(allowed);
    }

    @Test
    void finalStates() {
        assertThat(OrderStatus.PAID.isFinal()).isTrue();
        assertThat(OrderStatus.CANCELLED.isFinal()).isTrue();
        assertThat(OrderStatus.PENDING.isFinal()).isFalse();
    }

    @Test
    void orderRejectsIllegalTransition() {
        Order order = new Order(3);
        assertThatThrownBy(() -> order.changeStatus(OrderStatus.PAID))
                .isInstanceOf(InvalidTransitionException.class)
                .hasMessageContaining("PENDING to PAID");
    }

    @Test
    void totalUsesPriceAtOrderTime() {
        Order order = new Order(1);
        order.addItem(new Product("Lomo saltado", 3600, Category.MAIN), 2);
        order.addItem(new Product("Chicha morada", 900, Category.DRINK), 1);
        assertThat(order.getTotalCents()).isEqualTo(8100);
    }
}
