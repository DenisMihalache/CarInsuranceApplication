package com.example.carins.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "insuranceclaim")
public class InsuranceClaim {

@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;

@ManyToOne(optional = false, fetch = FetchType.LAZY)
private Car car;

@NotNull(message = "Claim date is required.")
private LocalDate claimDate;

@NotBlank(message = "Description is required.")
private String description;

@NotNull(message = "Amount is required.")
@Positive(message = "Amount must be > 0.")
private BigDecimal amount;

public Long getId() { return id; }
public Car getCar() { return car; }
public void setCar(Car car) { this.car = car; }
public LocalDate getClaimDate() { return claimDate; }
public void setClaimDate(LocalDate claimDate) { this.claimDate = claimDate; }
public String getDescription() { return description; }
public void setDescription(String description) { this.description = description; }
public BigDecimal getAmount() { return amount; }
public void setAmount(BigDecimal amount) { this.amount = amount; }

}