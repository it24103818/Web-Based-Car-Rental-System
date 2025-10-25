package com.quick.carrentify.controller;

import com.quick.carrentify.dto.CarDTO;
import com.quick.carrentify.service.CarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@Controller
@RequestMapping("/cars")
public class CarController {

    @Autowired
    private CarService carService;

    @GetMapping("/list")
    public String listCars(Model model) {
        List<CarDTO> cars = carService.getAllCars();
        model.addAttribute("cars", cars);
        return "cars/list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("car", new CarDTO());
        return "cars/create";
    }

    @PostMapping("/create")
    public String createCar(@Valid @ModelAttribute("car") CarDTO carDTO, BindingResult result) {
        if (result.hasErrors()) {
            return "cars/create";
        }
        carService.createCar(carDTO);
        return "redirect:/cars/list";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        CarDTO car = carService.getCarById(id);
        model.addAttribute("car", car);
        return "cars/edit";
    }

    @PostMapping("/edit/{id}")
    public String updateCar(@PathVariable Long id, @Valid @ModelAttribute("car") CarDTO carDTO, BindingResult result) {
        if (result.hasErrors()) {
            return "cars/edit";
        }
        carDTO.setId(id);
        carService.updateCar(carDTO);
        return "redirect:/cars/list";
    }

    @GetMapping("/delete/{id}")
    public String deleteCar(@PathVariable Long id) {
        carService.deleteCar(id);
        return "redirect:/cars/list";
    }
}