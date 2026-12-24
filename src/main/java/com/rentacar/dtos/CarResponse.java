package com.rentacar.dtos;

import com.rentacar.enums.CarStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CarResponse {

    private Long id;
    private String brand;
    private String model;
    private int year;
    private BigDecimal dailyPrice;
    private CarStatus status;
}
