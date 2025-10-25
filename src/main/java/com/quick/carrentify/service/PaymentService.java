package com.quick.carrentify.service;

import com.quick.carrentify.dto.PaymentDTO;

public interface PaymentService {
    PaymentDTO processPayment(PaymentDTO paymentDTO);
}

