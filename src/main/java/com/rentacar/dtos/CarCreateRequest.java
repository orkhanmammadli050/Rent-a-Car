package com.rentacar.dtos;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CarCreateRequest {

    @NotBlank(message = "Marka boş ola bilməz")
    private String brand;

    @NotBlank(message = "Model boş ola bilməz")
    private String model;

    @Min(value = 1990, message = "Avtomobilin ili düzgün deyil")
    private int year;

    @NotNull(message = "Qiymət boş ola bilməz")
    @Positive(message = "Qiymət müsbət olmalıdır")
    private BigDecimal dailyPrice;
}