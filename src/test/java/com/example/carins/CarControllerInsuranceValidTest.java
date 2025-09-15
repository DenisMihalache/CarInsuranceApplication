package com.example.carins;

import com.example.carins.service.CarService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CarServiceInsuranceValidTests {

    @Autowired
    CarService service;

    @Test
    void insuranceValidity_car1_2024_06_01_true() {
        assertTrue(service.isInsuranceValid(1L, LocalDate.parse("2024-06-01")));
    }

    @Test
    void insuranceValidity_car1_2025_06_01_true() {
     
        assertTrue(service.isInsuranceValid(1L, LocalDate.parse("2025-06-01")));
    }

    @Test
    void insuranceValidity_car2_2025_02_01_false() {
        assertFalse(service.isInsuranceValid(2L, LocalDate.parse("2025-02-01")));
    }

    @Test
    void throwsNotFound_whenCarMissing() {
        assertThrows(EntityNotFoundException.class,
                () -> service.isInsuranceValid(999L, LocalDate.parse("2025-06-01")));
    }
    
}