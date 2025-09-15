package com.example.carins.web;

import com.example.carins.model.Car;
import com.example.carins.repo.CarRepository;
import com.example.carins.repo.InsuranceClaimRepository;
import com.example.carins.repo.InsurancePolicyRepository;
import com.example.carins.service.CarService;
 
import com.example.carins.web.dto.CarDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class CarController {

    private final CarService service;
    private final CarRepository carRepository;
    private final InsurancePolicyRepository policyRepository;
    private final InsuranceClaimRepository claimRepository;
    public CarController(CarService service,
                         CarRepository carRepository,
                         InsurancePolicyRepository policyRepository,
                         InsuranceClaimRepository claimRepository
                         ) {
        this.service = service;
        this.carRepository = carRepository;
        this.policyRepository = policyRepository;
        this.claimRepository = claimRepository;
    }

    @GetMapping("/cars")
    public List<CarDto> getCars() {
        return service.listCars().stream().map(this::toDto).toList();
    }

    @GetMapping("/cars/{carId}/insurance-valid")
    public ResponseEntity<InsuranceValidityResponse> isInsuranceValid(@PathVariable Long carId, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        // TODO: validate date format and handle errors consistently
        if (date.isBefore(LocalDate.of(1900, 1, 1)) || date.isAfter(LocalDate.of(2100, 12, 31))) {
            throw new IllegalArgumentException("date must be between 1900-01-01 and 2100-12-31");
        }
        boolean valid = service.isInsuranceValid(carId, date);
        return ResponseEntity.ok(new InsuranceValidityResponse(carId, date.toString(), valid));
    }

    private CarDto toDto(Car c) {
        var o = c.getOwner();
        return new CarDto(c.getId(), c.getVin(), c.getMake(), c.getModel(), c.getYearOfManufacture(),
                o != null ? o.getId() : null,
                o != null ? o.getName() : null,
                o != null ? o.getEmail() : null);
    }

    public record InsuranceValidityResponse(Long carId, String date, boolean valid) {}

    @GetMapping("/cars/{carId}/history")
    public ResponseEntity<List<CarHistoryEvent>> getHistory(@PathVariable Long carId) {
        if (!carRepository.existsById(carId)) {
            return ResponseEntity.notFound().build();
        }

        var events = new ArrayList<CarHistoryEvent>();

        // Polițe: început/sfârșit
        var policies = policyRepository.findByCarId(carId);
        policies.sort(Comparator.comparing(p -> p.getStartDate()));
        for (var p : policies) {
            String provider = p.getProvider() != null ? p.getProvider() : "N/A";
            events.add(new CarHistoryEvent("POLICY_STARTED", p.getStartDate(),
                    "Policy " + p.getId() + " (" + provider + ")"));
            if (p.getEndDate() != null) {
                events.add(new CarHistoryEvent("POLICY_ENDED", p.getEndDate(),
                        "Policy " + p.getId() + " (" + provider + ")"));
            }
        }

        // Claims
        var claims = claimRepository.findByCarId(carId);
        claims.sort(Comparator.comparing(c -> c.getClaimDate()));
        for (var c : claims) {
            events.add(new CarHistoryEvent("CLAIM_REGISTERED", c.getClaimDate(),
                    "Claim " + c.getId() + " - " + c.getDescription()));
        }

        events.sort(Comparator.comparing(CarHistoryEvent::date).thenComparing(CarHistoryEvent::type));
        return ResponseEntity.ok(events);
    }

    public record CarHistoryEvent(String type, LocalDate date, String description) {}
}
