package com.rentacar.services;

import com.rentacar.dtos.RentalCreateRequest;
import com.rentacar.enums.RentalStatus;
import com.rentacar.models.Rental;

import java.util.List;

public interface RentalService {

    List<Rental> getAllRentals(RentalStatus status);

    Rental getRentalById(Long id);

    Rental createRental(Long carId, String username,
                        RentalCreateRequest request);
    Rental completeRental(Long id);

    void deleteRental(Long id);

    Rental cancelRental(Long id, String username);

    List<Rental> getMyRentals(String username);

}
