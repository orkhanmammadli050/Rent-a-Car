package com.rentacar.services.impl;

import com.rentacar.dtos.DashboardStatsResponse;
import com.rentacar.enums.RentalStatus;
import com.rentacar.models.Car;
import com.rentacar.repositories.CarRepository;
import com.rentacar.repositories.CustomerRepository;
import com.rentacar.repositories.RentalRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardServiceImplTest {

    @Mock
    private CarRepository carRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private RentalRepository rentalRepository;

    @InjectMocks
    private DashboardServiceImpl dashboardService;

    @Test
    void getStats_whenNoRentalsExist_returnsZerosAndDefaultMostRented() {
        when(carRepository.count()).thenReturn(0L);
        when(customerRepository.count()).thenReturn(0L);
        when(rentalRepository.count()).thenReturn(0L);
        when(rentalRepository.getTotalRevenueByStatus(RentalStatus.COMPLETED)).thenReturn(BigDecimal.ZERO);
        when(rentalRepository.findMostRentedCars(any(PageRequest.class))).thenReturn(List.of());

        DashboardStatsResponse stats = dashboardService.getStats();

        assertThat(stats.getTotalCars()).isZero();
        assertThat(stats.getTotalRevenue()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(stats.getMostRentedCarBrand()).isEqualTo("-");
        assertThat(stats.getMostRentedCarModel()).isEqualTo("-");
        assertThat(stats.getMostRentedCarCount()).isZero();
    }

    @Test
    void getStats_whenMostRentedCarExists_returnsItsBrandAndModel() {
        Car topCar = new Car();
        topCar.setBrand("BMW");
        topCar.setModel("X5");

        when(carRepository.count()).thenReturn(10L);
        when(customerRepository.count()).thenReturn(5L);
        when(rentalRepository.count()).thenReturn(20L);
        when(rentalRepository.getTotalRevenueByStatus(RentalStatus.COMPLETED))
                .thenReturn(BigDecimal.valueOf(5000));
        List<Object[]> mostRented = new java.util.ArrayList<>();
        mostRented.add(new Object[]{topCar, 7L});
        when(rentalRepository.findMostRentedCars(any(PageRequest.class))).thenReturn(mostRented);

        DashboardStatsResponse stats = dashboardService.getStats();

        assertThat(stats.getMostRentedCarBrand()).isEqualTo("BMW");
        assertThat(stats.getMostRentedCarModel()).isEqualTo("X5");
        assertThat(stats.getMostRentedCarCount()).isEqualTo(7L);
        assertThat(stats.getTotalRevenue()).isEqualByComparingTo(BigDecimal.valueOf(5000));
    }

    @Test
    void getStats_revenueComesOnlyFromCompletedRentals() {
        when(carRepository.count()).thenReturn(1L);
        when(customerRepository.count()).thenReturn(1L);
        when(rentalRepository.count()).thenReturn(1L);
        when(rentalRepository.getTotalRevenueByStatus(RentalStatus.COMPLETED))
                .thenReturn(BigDecimal.valueOf(300));
        when(rentalRepository.findMostRentedCars(any(PageRequest.class))).thenReturn(List.of());

        dashboardService.getStats();

        verify(rentalRepository).getTotalRevenueByStatus(RentalStatus.COMPLETED);
        verify(rentalRepository, never()).getTotalRevenueByStatus(RentalStatus.CANCELLED);
    }
}