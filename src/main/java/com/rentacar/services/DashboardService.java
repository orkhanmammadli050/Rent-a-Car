package com.rentacar.services;

import com.rentacar.dtos.DashboardStatsResponse;
import com.rentacar.models.Rental;

import java.util.List;

public interface DashboardService {

    DashboardStatsResponse getStats();
}
