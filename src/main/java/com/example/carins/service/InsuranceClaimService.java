package com.example.carins.service;

import com.example.carins.model.Car;
import com.example.carins.model.InsuranceClaim;
import com.example.carins.repo.CarRepository;
import com.example.carins.repo.InsuranceClaimRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class InsuranceClaimService {

    private final CarRepository carRepository;
    private final InsuranceClaimRepository claimRepository;

    public InsuranceClaimService(CarRepository carRepository, InsuranceClaimRepository claimRepository) {
        this.carRepository = carRepository;
        this.claimRepository = claimRepository;
    }

    @Transactional
    public InsuranceClaim createClaim(Long carId, LocalDate claimDate, String description, BigDecimal amount) {
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new EntityNotFoundException("Car not found: " + carId));

        InsuranceClaim claim = new InsuranceClaim();
        claim.setCar(car);
        claim.setClaimDate(claimDate);
        claim.setDescription(description);
        claim.setAmount(amount);
        return claimRepository.save(claim);
    }
}