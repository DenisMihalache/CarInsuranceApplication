package com.example.carins.web;

import com.example.carins.model.InsuranceClaim;
import com.example.carins.service.InsuranceClaimService;
import com.example.carins.web.dto.InsuranceClaimDto;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/cars/{carId}/claims")
public class InsuranceClaimController {

    private final InsuranceClaimService claimService;

    public InsuranceClaimController(InsuranceClaimService claimService) {
        this.claimService = claimService;
    }

    @PostMapping
    public ResponseEntity<ClaimResponse> createClaim(@PathVariable Long carId, @Valid @RequestBody InsuranceClaimDto req) {
        InsuranceClaim claim = claimService.createClaim(carId, req.claimDate(), req.description(), req.amount());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(claim.getId())
                .toUri();
        return ResponseEntity.created(location).body(new ClaimResponse(
                claim.getId(), carId, claim.getClaimDate(), claim.getDescription(), claim.getAmount().toPlainString()
        ));
    }

    public record ClaimResponse(Long id, Long carId, java.time.LocalDate claimDate, String description, String amount) {}
}