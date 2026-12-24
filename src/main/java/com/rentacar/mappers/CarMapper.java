package com.rentacar.mappers;


import com.rentacar.dtos.CarCreateRequest;
import com.rentacar.dtos.CarResponse;
import com.rentacar.dtos.CarUpdateRequest;
import com.rentacar.models.Car;

public class CarMapper {

    public static CarResponse toResponse(Car car) {
        return new CarResponse(
                car.getId(),
                car.getBrand(),
                car.getModel(),
                car.getYear(),
                car.getDailyPrice(),
                car.getStatus()
        );
    }

    public static Car toEntity(CarCreateRequest request) {
        Car car = new Car();
        car.setBrand(request.getBrand());
        car.setModel(request.getModel());
        car.setYear(request.getYear());
        car.setDailyPrice(request.getDailyPrice());
        return car;
    }

    public static Car toEntity(CarUpdateRequest request) {
        Car car = new Car();
        car.setBrand(request.getBrand());
        car.setModel(request.getModel());
        car.setYear(request.getYear());
        car.setDailyPrice(request.getDailyPrice());
        car.setStatus(request.getStatus());
        return car;
    }
}
