package com.rentacar.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DashboardStatsResponse {

    private long totalCars;
    private long totalCustomers;
    private long totalRentals;
    private BigDecimal totalRevenue;
    private String mostRentedCarBrand;
    private String mostRentedCarModel;
    private long mostRentedCarCount;
}
