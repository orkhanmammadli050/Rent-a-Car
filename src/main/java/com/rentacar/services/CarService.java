package com.rentacar.services;

import com.rentacar.enums.CarStatus;
import com.rentacar.models.Car;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface CarService {

    Page<Car> getAllCars(String brand, CarStatus status, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);

    Car getCarById(Long id);

    Car createCar(Car car);

    Car updateCar(Long id, Car updatedCar);

    void deleteCar(Long id);

    boolean isCarAvailable(Long carId, LocalDate startDate, LocalDate endDate);
}
