package com.rentacar.mappers;

import com.rentacar.dtos.RentalResponse;
import com.rentacar.models.Rental;

public class RentalMapper {
    public static RentalResponse toResponse(Rental rental) {
        return new RentalResponse(
                rental.getId(),
                CarMapper.toResponse(rental.getCar()),
                CustomerMapper.toResponse(rental.getCustomer()),
                rental.getStartDate(),
                rental.getEndDate(),
                rental.getTotalPrice(),
                rental.getStatus()
        );
    }
}
