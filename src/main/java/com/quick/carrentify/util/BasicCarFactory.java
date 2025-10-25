package com.quick.carrentify.util;

import com.quick.carrentify.dto.CarDTO;

public class BasicCarFactory implements CarFactory {
    @Override
    public CarDTO createCar() {
        return new CarDTO();
    }
}