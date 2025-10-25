package com.quick.carrentify.util;

import com.quick.carrentify.entity.Car;

public class InsuranceDecorator extends CarDecorator {
    public InsuranceDecorator(Car decoratedCar) {
        super(decoratedCar);
    }

    @Override
    public Double getPricePerDay() {
        return decoratedCar.getPricePerDay() + 20.0; // Add insurance cost
    }

    @Override
    public String getStatus() {
        return decoratedCar.getStatus() + ", Insurance";
    }
}
