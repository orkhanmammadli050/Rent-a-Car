package com.rentacar.services;

import com.rentacar.dtos.CustomerUpdateRequest;
import com.rentacar.models.Customer;

import java.util.List;

public interface CustomerService {
    List<Customer> getAllCustomers();

    Customer getCustomerById(Long id);

    Customer getCurrentCustomer(String username);

    void deleteCustomer(Long id);

    Customer updateCurrentCustomer(
            String username,
            CustomerUpdateRequest request
    );
}
