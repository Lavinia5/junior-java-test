package com.example.carins.service;

import com.example.carins.model.Car;
import com.example.carins.repo.CarRepository;
import com.example.carins.repo.InsurancePolicyRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class CarService {

    private final CarRepository carRepository;
    private final InsurancePolicyRepository policyRepository;

    public CarService(CarRepository carRepository, InsurancePolicyRepository policyRepository) {
        this.carRepository = carRepository;
        this.policyRepository = policyRepository;
    }

    public List<Car> listCars() {
        return carRepository.findAll();
    }

    public boolean isInsuranceValid(Long carId, LocalDate date) {
        if (carId == null || date == null) {
            throw new IllegalArgumentException("Car ID and date must not be null");
        }

        // 1. Verificam daca mașina exista
        Optional<Car> carOpt = carRepository.findById(carId);
        if (carOpt.isEmpty()) {
            throw new IllegalArgumentException("Car not found: " + carId);
        }

        // 2. Validam date imposibile
        if (date.getYear() < 1900 || date.getYear() > 2100) {
            throw new IllegalArgumentException("Date out of supported range (1900-2100)");
        }

        // 3. Verificam daca exista polița activa
        return policyRepository.existsActiveOnDate(carId, date);
    }
    public boolean insuranceValidityBasic(Long carId, LocalDate date) {

        return isInsuranceValid(carId, date);
    }

}
