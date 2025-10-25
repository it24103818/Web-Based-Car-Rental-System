package com.quick.carrentify.util;

import com.quick.carrentify.entity.Car;

public class GpsDecorator extends CarDecorator {
    public GpsDecorator(Car decoratedCar) {
        super(decoratedCar);
    }

    @Override
    public Double getPricePerDay() {
        return decoratedCar.getPricePerDay() + 10.0;
    }

    @Override
    public String getStatus() {
        return decoratedCar.getStatus() + ", GPS";
    }
}
