package com.quick.carrentify.util;

import com.quick.carrentify.entity.Car;

// Decorator Pattern: Abstract decorator for adding features to cars
public abstract class CarDecorator extends Car {
    protected Car decoratedCar;

    public CarDecorator(Car decoratedCar) {
        this.decoratedCar = decoratedCar;
    }

    @Override
    public String getStatus() {
        return decoratedCar.getStatus();
    }

    @Override
    public void setStatus(String status) {
        decoratedCar.setStatus(status);
    }
}