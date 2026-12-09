package dev.mike.pulse.domain;

public class InvalidTransitionException extends RuntimeException {

    public InvalidTransitionException(Long orderId, OrderStatus from, OrderStatus to) {
        super("Order %s cannot go from %s to %s".formatted(orderId, from, to));
    }
}
