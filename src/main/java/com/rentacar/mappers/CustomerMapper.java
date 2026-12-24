package com.rentacar.mappers;

import com.rentacar.dtos.CustomerResponse;
import com.rentacar.models.Customer;

public class CustomerMapper {
    public static CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getPhoneNumber(),
                customer.getDrivingLicenseNumber()
        );
    }
}
