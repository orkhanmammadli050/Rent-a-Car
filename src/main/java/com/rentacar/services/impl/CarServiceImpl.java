package com.rentacar.services.impl;

import com.rentacar.enums.CarStatus;
import com.rentacar.enums.RentalStatus;
import com.rentacar.exceptions.ResourceNotFoundException;
import com.rentacar.models.Car;
import com.rentacar.models.Rental;
import com.rentacar.repositories.CarRepository;
import com.rentacar.repositories.RentalRepository;
import com.rentacar.services.CarService;
import com.rentacar.specifications.CarSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Year;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CarServiceImpl implements CarService {

    private final CarRepository carRepository;
    private final RentalRepository rentalRepository;


    @Override
    public Page<Car> getAllCars(String brand, CarStatus status, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        Specification<Car> spec = Specification
                .where(CarSpecification.hasBrand(brand))
                .and(CarSpecification.hasStatus(status))
                .and(CarSpecification.hasMinPrice(minPrice))
                .and(CarSpecification.hasMaxPrice(maxPrice));

        return carRepository.findAll(spec, pageable);
    }

    @Override
    public Car getCarById(Long id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Avtomobil tapılmadı, id: " + id));
    }

    @Override
    public Car createCar(Car car) {
        validateYear(car.getYear());
        car.setId(null);
        car.setStatus(CarStatus.AVAILABLE);
        return carRepository.save(car);
    }

    @Override
    public Car updateCar(Long id, Car updatedCar) {
        validateYear(updatedCar.getYear());
        Car existingCar = getCarById(id);

        existingCar.setBrand(updatedCar.getBrand());
        existingCar.setModel(updatedCar.getModel());
        existingCar.setYear(updatedCar.getYear());
        existingCar.setDailyPrice(updatedCar.getDailyPrice());
        if (updatedCar.getStatus() != null) {
            existingCar.setStatus(updatedCar.getStatus());
        }

        return carRepository.save(existingCar);
    }

    @Override
    public void deleteCar(Long id) {
        if (!carRepository.existsById(id)) {
            throw new ResourceNotFoundException("Avtomobil tapılmadı, id: " + id);
        }
        carRepository.deleteById(id);
    }


    @Override
    public boolean isCarAvailable(
            Long carId,
            LocalDate startDate,
            LocalDate endDate) {

        Car car = getCarById(carId);

        if (startDate == null || endDate == null ||
                !endDate.isAfter(startDate)) {
            throw new IllegalArgumentException(
                    "İcarə tarixləri düzgün deyil");
        }

        if (car.getStatus() == CarStatus.MAINTENANCE) {
            return false;
        }

        List<Rental> overlapping =
                rentalRepository.findOverlappingRentals(
                        carId,
                        startDate,
                        endDate,
                        RentalStatus.ACTIVE
                );

        return overlapping.isEmpty();
    }

    private void validateYear(int year) {
        int maxYear = Year.now().getValue() + 1;
        if (year > maxYear) {
            throw new IllegalArgumentException(
                    "Avtomobilin ili düzgün deyil (maksimum " + maxYear + " ola bilər)");
        }
    }

}
