package com.example.carins.controller;

import com.example.carins.model.InsurancePolicy;
import com.example.carins.repo.CarRepository;
import com.example.carins.repo.InsurancePolicyRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;

@RestController
@RequestMapping("/policies")
public class InsurancePolicyController {

    private final InsurancePolicyRepository policyRepository;
    private final CarRepository carRepository;

    public InsurancePolicyController(InsurancePolicyRepository policyRepository, CarRepository carRepository) {
        this.policyRepository = policyRepository;
        this.carRepository = carRepository;
    }

    // Creeaza o polita noua
    @PostMapping
    public ResponseEntity<InsurancePolicy> createPolicy(@Valid @RequestBody InsurancePolicy policy) {
        InsurancePolicy saved = policyRepository.save(policy);
        return ResponseEntity.ok(saved);
    }

    // ---------- GET /api/cars/{carId}/insurance-valid?date=YYYY-MM-DD ----------
    @GetMapping("/cars/{carId}/insurance-valid")
    public ResponseEntity<?> checkInsuranceValidity(
            @PathVariable Long carId,
            @RequestParam String date) {

        // 1. Verificam daca masina exista
        Optional<?> carOpt = carRepository.findById(carId);
        if (carOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // 2. Validăm formatul datei
        LocalDate parsedDate;
        try {
            parsedDate = LocalDate.parse(date); // ISO format YYYY-MM-DD
        } catch (DateTimeParseException ex) {
            return ResponseEntity.badRequest().body("Invalid date format. Expected YYYY-MM-DD");
        }

        // 3. Validam date imposibile (ex: in afara intervalului suportat)
        if (parsedDate.getYear() < 1900 || parsedDate.getYear() > 2100) {
            return ResponseEntity.badRequest().body("Date out of supported range (1900-2100)");
        }

        // 4. Verificam daca exista polița activa
        boolean isValid = policyRepository.existsActiveOnDate(carId, parsedDate);

        return ResponseEntity.ok(isValid);
    }
}
