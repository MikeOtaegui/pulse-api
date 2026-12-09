package dev.mike.pulse.error;

/** A valid request that the business rules reject (e.g. ordering an inactive product). */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
