package com.rentacar.controllers;

import com.rentacar.dtos.CustomerResponse;
import com.rentacar.mappers.CustomerMapper;
import com.rentacar.models.Customer;
import com.rentacar.services.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.rentacar.dtos.CustomerUpdateRequest;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        List<CustomerResponse> responses = customerService.getAllCustomers()
                .stream()
                .map(CustomerMapper::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/me")
    public ResponseEntity<CustomerResponse> getMyProfile(java.security.Principal principal) {
        Customer customer = customerService.getCurrentCustomer(principal.getName());
        return ResponseEntity.ok(CustomerMapper.toResponse(customer));
    }


    @PutMapping("/me")
    public ResponseEntity<CustomerResponse> updateMyProfile(
            @Valid @RequestBody CustomerUpdateRequest request,
            java.security.Principal principal) {

        Customer updated = customerService.updateCurrentCustomer(
                principal.getName(),
                request
        );

        return ResponseEntity.ok(
                CustomerMapper.toResponse(updated)
        );
    }


    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable Long id) {
        return ResponseEntity.ok(CustomerMapper.toResponse(customerService.getCustomerById(id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }
}
