package com.rentacar.services.impl;

import com.rentacar.dtos.DashboardStatsResponse;
import com.rentacar.enums.RentalStatus;
import com.rentacar.models.Car;
import com.rentacar.models.Rental;
import com.rentacar.repositories.CarRepository;
import com.rentacar.repositories.CustomerRepository;
import com.rentacar.repositories.RentalRepository;
import com.rentacar.services.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final CarRepository carRepository;
    private final CustomerRepository customerRepository;
    private final RentalRepository rentalRepository;

    @Override
    public DashboardStatsResponse getStats() {
        long totalCars = carRepository.count();
        long totalCustomers = customerRepository.count();
        long totalRentals = rentalRepository.count();
        BigDecimal totalRevenue = rentalRepository.getTotalRevenueByStatus(RentalStatus.COMPLETED);

        List<Object[]> mostRented = rentalRepository.findMostRentedCars(PageRequest.of(0, 1));

        String brand = "-";
        String model = "-";
        long count = 0;

        if (!mostRented.isEmpty()) {
            Object[] top = mostRented.get(0);
            Car car = (Car) top[0];
            brand = car.getBrand();
            model = car.getModel();
            count = (Long) top[1];
        }

        return new DashboardStatsResponse(totalCars, totalCustomers, totalRentals, totalRevenue, brand, model, count);
    }
}
