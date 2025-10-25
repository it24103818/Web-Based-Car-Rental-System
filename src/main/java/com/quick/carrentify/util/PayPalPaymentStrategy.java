package com.quick.carrentify.util;

public class PayPalPaymentStrategy implements PaymentStrategy {
    @Override
    public boolean processPayment(Double amount) {
        // Simulate PayPal payment processing
        System.out.println("Processing PayPal payment of $" + amount);
        return true; // Assume success for simplicity
    }
}
