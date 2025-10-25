package com.quick.carrentify.util;

public class CreditCardPaymentStrategy implements PaymentStrategy {
    @Override
    public boolean processPayment(Double amount) {
        // Simulate credit card payment processing
        System.out.println("Processing credit card payment of $" + amount);
        return true; // Assume success for simplicity
    }
}