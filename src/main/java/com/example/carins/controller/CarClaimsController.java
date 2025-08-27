package com.example.carins.controller;

import com.example.carins.model.Car;
import com.example.carins.model.InsuranceClaim;
import com.example.carins.repo.CarRepository;
import com.example.carins.repo.InsuranceClaimRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/cars")
public class CarClaimsController {

    private final CarRepository carRepository;
    private final InsuranceClaimRepository claimRepository;

    public CarClaimsController(CarRepository carRepository, InsuranceClaimRepository claimRepository) {
        this.carRepository = carRepository;
        this.claimRepository = claimRepository;
    }

    // ---------- POST /api/cars/{carId}/claims ----------
    @PostMapping("/{carId}/claims")
    public ResponseEntity<InsuranceClaim> registerClaim(
            @PathVariable Long carId,
            @Valid @RequestBody InsuranceClaim claim) {

        Optional<Car> carOpt = carRepository.findById(carId);
        if (carOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        claim.setCar(carOpt.get());
        InsuranceClaim saved = claimRepository.save(claim);

        URI location = URI.create("/api/cars/" + carId + "/claims/" + saved.getId());
        return ResponseEntity.created(location).body(saved);
    }

    // ---------- GET /api/cars/{carId}/history ----------
    @GetMapping("/{carId}/history")
    public ResponseEntity<List<InsuranceClaim>> getCarHistory(@PathVariable Long carId) {
        Optional<Car> carOpt = carRepository.findById(carId);
        if (carOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        List<InsuranceClaim> history = claimRepository.findByCarIdOrderByClaimDateAsc(carId);
        return ResponseEntity.ok(history);
    }
}
