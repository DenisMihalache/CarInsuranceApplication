package com.example.carins.web.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record InsuranceClaimDto(
        @NotNull(message = "Claim date is required.") LocalDate claimDate,
        @NotBlank(message = "Description is required.") String description,
        @NotNull(message = "Amount is required.") @Positive(message = "Amount must be > 0.") BigDecimal amount
) {}