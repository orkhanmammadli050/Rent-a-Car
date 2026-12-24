package com.rentacar.controllers;

import com.rentacar.dtos.CarCreateRequest;
import com.rentacar.dtos.CarResponse;
import com.rentacar.dtos.CarUpdateRequest;
import com.rentacar.enums.CarStatus;
import com.rentacar.mappers.CarMapper;
import com.rentacar.models.Car;
import com.rentacar.services.CarService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
public class CarController {

    private final CarService carService;

    @GetMapping
    public ResponseEntity<Page<CarResponse>> getAllCars(
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) CarStatus status,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @ParameterObject Pageable pageable) {
        Page<Car> cars = carService.getAllCars(brand, status, minPrice, maxPrice, pageable);
        return ResponseEntity.ok(cars.map(CarMapper::toResponse));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CarResponse> getCarById(@PathVariable Long id) {
        return ResponseEntity.ok(CarMapper.toResponse(carService.getCarById(id)));
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<Boolean> checkAvailability(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(carService.isCarAvailable(id, startDate, endDate));
    }

    @PostMapping
    public ResponseEntity<CarResponse> createCar(@Valid @RequestBody CarCreateRequest request) {
        Car savedCar = carService.createCar(CarMapper.toEntity(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(CarMapper.toResponse(savedCar));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CarResponse> updateCar(@PathVariable Long id, @Valid @RequestBody CarUpdateRequest request) {
        return ResponseEntity.ok(CarMapper.toResponse(carService.updateCar(id, CarMapper.toEntity(request))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCar(@PathVariable Long id) {
        carService.deleteCar(id);
        return ResponseEntity.noContent().build();
    }
}
