package com.example.carins.service;

import com.example.carins.model.Car;
import com.example.carins.model.InsurancePolicy;
import com.example.carins.repo.CarRepository;
import com.example.carins.repo.InsurancePolicyRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class CarService {

    private static final Logger log = LoggerFactory.getLogger(CarService.class);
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
        if (carId == null || date == null)
        // TODO: optionally throw NotFound if car does not exist
        {
            throw new IllegalArgumentException("Car id and date are required");
        }
        if (!carRepository.existsById(carId)) {
            throw new EntityNotFoundException("Car not found: " + carId);
        }
        return policyRepository.existsActiveOnDate(carId, date);
    }

    @Transactional
    @Scheduled(cron = "0 * * * * *")
    public void logRecentPolicyExpirations() {
        
        if (LocalTime.now().isAfter(LocalTime.of(1, 0))) return;

        var expiredOn = java.time.LocalDate.now().minusDays(1);
        var toLog = policyRepository.findByEndDateAndExpiredNotifiedFalse(expiredOn);

        for (InsurancePolicy p : toLog) {
            Long carId = p.getCar() != null ? p.getCar().getId() : null;
            log.info("Policy {} for car {} expired on {}", p.getId(), carId, p.getEndDate());
            p.setExpiredNotified(true);
        }
        if (!toLog.isEmpty()) {
            policyRepository.saveAll(toLog);
        }
    }
}
