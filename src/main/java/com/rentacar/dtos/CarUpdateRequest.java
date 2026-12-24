package com.rentacar.dtos;

import com.rentacar.enums.CarStatus;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CarUpdateRequest {

    @NotBlank(message = "Marka boş ola bilməz")
    private String brand;

    @NotBlank(message = "Model boş ola bilməz")
    private String model;

    @Min(value = 1990, message = "Avtomobilin ili düzgün deyil")
    private int year;

    @NotNull(message = "Qiymət boş ola bilməz")
    @Positive(message = "Qiymət müsbət olmalıdır")
    private BigDecimal dailyPrice;

    // admin istəsə statusu (AVAILABLE/MAINTENANCE və s.) əllə dəyişə bilsin deyə opsional saxlanıldı
    private CarStatus status;
}