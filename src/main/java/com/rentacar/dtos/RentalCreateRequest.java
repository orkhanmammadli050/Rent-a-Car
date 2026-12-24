package com.rentacar.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class RentalCreateRequest {

    @NotNull(message = "Başlanğıc tarixi boş ola bilməz")
    private LocalDate startDate;

    @NotNull(message = "Bitiş tarixi boş ola bilməz")
    private LocalDate endDate;
}
