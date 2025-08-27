package com.example.carins;

import com.example.carins.model.Car;
import com.example.carins.model.InsurancePolicy;
import com.example.carins.model.Owner;
import com.example.carins.repo.CarRepository;
import com.example.carins.repo.InsurancePolicyRepository;
import com.example.carins.repo.OwnerRepository;
import com.example.carins.scheduler.PolicyExpirationScheduler;
import com.example.carins.service.CarService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CarInsuranceApplicationTests {

    @Autowired
    CarService service;

    @Autowired
    CarRepository carRepository;

    @Autowired
    InsurancePolicyRepository policyRepository;

    @Autowired
    PolicyExpirationScheduler scheduler;

    @Autowired
    OwnerRepository ownerRepository;

    @Test
    void insuranceValidityBasic_ValidAndInvalidCases() {
        // Cazuri valide
        assertTrue(service.isInsuranceValid(1L, LocalDate.parse("2024-06-01")));

        // Caz invalid
        assertFalse(service.isInsuranceValid(2L, LocalDate.parse("2025-02-01")));
    }

    @Test
    void insuranceValidityInvalidCar() {
        Exception ex = assertThrows(IllegalArgumentException.class,
                () -> service.isInsuranceValid(999L, LocalDate.parse("2025-08-27")));
        assertEquals("Car not found: 999", ex.getMessage());
    }

    @Test
    void insuranceValidityImpossibleDate() {
        Exception ex = assertThrows(IllegalArgumentException.class,
                () -> service.isInsuranceValid(1L, LocalDate.parse("1800-01-01")));
        assertEquals("Date out of supported range (1900-2100)", ex.getMessage());
    }

    @Test
    void insuranceValidityNullInputs() {
        Exception ex1 = assertThrows(IllegalArgumentException.class,
                () -> service.isInsuranceValid(null, LocalDate.parse("2025-08-27")));
        assertEquals("Car ID and date must not be null", ex1.getMessage());

        Exception ex2 = assertThrows(IllegalArgumentException.class,
                () -> service.isInsuranceValid(1L, null));
        assertEquals("Car ID and date must not be null", ex2.getMessage());
    }

    @Test
    void schedulerLogsExpiredPolicy() {
        Owner owner = ownerRepository.findById(1L).orElseThrow();

        // Creez un Car legat de owner
        Car car = new Car();
        car.setVin("VIN12345");
        car.setMake("Dacia");

        car.setModel("Logan");
        car.setYearOfManufacture(2018);
        car.setOwner(owner);
        carRepository.save(car);

        // Creez o polita care a expirat ieri
        InsurancePolicy policy = new InsurancePolicy();
        policy.setCar(car);
        policy.setProvider("TestProvider");
        policy.setStartDate(LocalDate.now().minusYears(1));
        policy.setEndDate(LocalDate.now().minusDays(1));
        policyRepository.save(policy);

        // Apelez manual schedulerul (în mod normal ar rula automat din oră în oră)
        scheduler.checkExpiredPolicies();
    }
}
