package com.rentacar.services.impl;

import com.rentacar.enums.CarStatus;
import com.rentacar.enums.RentalStatus;
import com.rentacar.exceptions.ResourceNotFoundException;
import com.rentacar.models.Car;
import com.rentacar.models.Rental;
import com.rentacar.repositories.CarRepository;
import com.rentacar.repositories.RentalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CarServiceImplTest {

    @Mock
    private CarRepository carRepository;

    @Mock
    private RentalRepository rentalRepository;

    @InjectMocks
    private CarServiceImpl carService;

    private Car car;

    @BeforeEach
    void setUp() {
        car = new Car();
        car.setId(1L);
        car.setBrand("Toyota");
        car.setModel("Corolla");
        car.setYear(2022);
        car.setDailyPrice(BigDecimal.valueOf(50));
        car.setStatus(CarStatus.AVAILABLE);
    }

    @Test
    void createCar_alwaysResetsIdAndSetsStatusAvailable() {
        car.setId(999L);
        car.setStatus(CarStatus.MAINTENANCE);
        when(carRepository.save(any(Car.class))).thenAnswer(inv -> inv.getArgument(0));

        Car result = carService.createCar(car);

        assertThat(result.getId()).isNull();
        assertThat(result.getStatus()).isEqualTo(CarStatus.AVAILABLE);
    }

    @Test
    void createCar_whenYearIsTooFarInFuture_throwsIllegalArgumentException() {
        car.setYear(Year.now().getValue() + 5);

        assertThatThrownBy(() -> carService.createCar(car))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ili düzgün deyil");

        verify(carRepository, never()).save(any());
    }

    @Test
    void createCar_whenYearIsNextYear_savesSuccessfully() {
        car.setYear(Year.now().getValue() + 1);
        when(carRepository.save(any(Car.class))).thenAnswer(inv -> inv.getArgument(0));

        Car result = carService.createCar(car);

        assertThat(result).isNotNull();
    }

    @Test
    void updateCar_whenYearIsTooFarInFuture_throwsExceptionBeforeLoadingCar() {
        car.setYear(Year.now().getValue() + 10);

        assertThatThrownBy(() -> carService.updateCar(1L, car))
                .isInstanceOf(IllegalArgumentException.class);

        verify(carRepository, never()).findById(anyLong());
    }

    @Test
    void updateCar_whenCarNotFound_throwsResourceNotFoundException() {
        when(carRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> carService.updateCar(99L, car))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateCar_whenStatusNotProvided_keepsExistingStatus() {
        Car existing = new Car();
        existing.setId(1L);
        existing.setStatus(CarStatus.RENTED);
        when(carRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(carRepository.save(any(Car.class))).thenAnswer(inv -> inv.getArgument(0));

        Car updateRequest = new Car();
        updateRequest.setBrand("Honda");
        updateRequest.setModel("Civic");
        updateRequest.setYear(2023);
        updateRequest.setDailyPrice(BigDecimal.valueOf(60));
        updateRequest.setStatus(null);
        // status göndərilmir (null)

        Car result = carService.updateCar(1L, updateRequest);

        assertThat(result.getStatus()).isEqualTo(CarStatus.RENTED);
        assertThat(result.getBrand()).isEqualTo("Honda");
    }

    @Test
    void deleteCar_whenCarNotFound_throwsResourceNotFoundException() {
        when(carRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> carService.deleteCar(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(carRepository, never()).deleteById(any());
    }

    @Test
    void deleteCar_whenCarExists_deletesSuccessfully() {
        when(carRepository.existsById(1L)).thenReturn(true);

        carService.deleteCar(1L);

        verify(carRepository).deleteById(1L);
    }

    @Test
    void isCarAvailable_whenEndDateNotAfterStartDate_throwsIllegalArgumentException() {
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));
        LocalDate date = LocalDate.now();

        assertThatThrownBy(() -> carService.isCarAvailable(1L, date, date))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void isCarAvailable_whenCarInMaintenance_returnsFalseWithoutCheckingRentals() {
        car.setStatus(CarStatus.MAINTENANCE);
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));

        boolean available = carService.isCarAvailable(1L, LocalDate.now(), LocalDate.now().plusDays(2));

        assertThat(available).isFalse();
        verify(rentalRepository, never()).findOverlappingRentals(any(), any(), any(), any());
    }

    @Test
    void isCarAvailable_whenNoOverlappingRentals_returnsTrue() {
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));
        when(rentalRepository.findOverlappingRentals(eq(1L), any(), any(), eq(RentalStatus.ACTIVE)))
                .thenReturn(List.of());

        boolean available = carService.isCarAvailable(1L, LocalDate.now(), LocalDate.now().plusDays(2));

        assertThat(available).isTrue();
    }

    @Test
    void isCarAvailable_whenOverlappingRentalExists_returnsFalse() {
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));
        when(rentalRepository.findOverlappingRentals(eq(1L), any(), any(), eq(RentalStatus.ACTIVE)))
                .thenReturn(List.of(new Rental()));

        boolean available = carService.isCarAvailable(1L, LocalDate.now(), LocalDate.now().plusDays(2));

        assertThat(available).isFalse();
    }
}