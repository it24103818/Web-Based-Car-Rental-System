package com.quick.carrentify.service.impl;

import com.quick.carrentify.dto.PaymentDTO;
import com.quick.carrentify.entity.Payment;
import com.quick.carrentify.exception.ResourceNotFoundException;
import com.quick.carrentify.exception.ValidationException;
import com.quick.carrentify.repository.PaymentRepository;
import com.quick.carrentify.service.PaymentService;
import com.quick.carrentify.util.CreditCardPaymentStrategy;
import com.quick.carrentify.util.PayPalPaymentStrategy;
import com.quick.carrentify.util.PaymentStrategy;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public PaymentDTO processPayment(PaymentDTO paymentDTO) {
        // Strategy Pattern: Select payment strategy based on method
        PaymentStrategy strategy = paymentDTO.getPaymentMethod().equalsIgnoreCase("credit_card") ?
                new CreditCardPaymentStrategy() : new PayPalPaymentStrategy();

        boolean paymentSuccess = strategy.processPayment(paymentDTO.getAmount());
        if (!paymentSuccess) {
            throw new ValidationException("Payment processing failed");
        }

        Payment payment = modelMapper.map(paymentDTO, Payment.class);
        payment.setStatus("COMPLETED");
        payment = paymentRepository.save(payment);
        return modelMapper.map(payment, PaymentDTO.class);
    }
}
