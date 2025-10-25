package com.quick.carrentify.util;

// Strategy Pattern: Defines payment processing strategy
public interface PaymentStrategy {
    boolean processPayment(Double amount);
}
