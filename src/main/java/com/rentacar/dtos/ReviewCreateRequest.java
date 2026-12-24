package com.rentacar.dtos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReviewCreateRequest {
    @Min(value = 1, message = "Reytinq minimum 1 olmalıdır")
    @Max(value = 5, message = "Reytinq maksimum 5 olmalıdır")
    private int rating;

    @NotBlank(message = "Şərh boş ola bilməz")
    private String comment;
}
