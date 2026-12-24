package com.rentacar.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReviewResponse {
    private Long id;
    private String carBrand;
    private String carModel;
    private String customerName;
    private int rating;
    private String comment;
    private LocalDateTime createdAt;
}
