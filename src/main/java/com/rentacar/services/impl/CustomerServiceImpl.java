package com.rentacar.services.impl;

import com.rentacar.exceptions.ResourceNotFoundException;
import com.rentacar.models.Customer;
import com.rentacar.repositories.CustomerRepository;
import com.rentacar.services.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.rentacar.dtos.CustomerUpdateRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    @Override
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @Override
    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Müştəri tapılmadı, id: " + id));
    }


    @Override
    @Transactional
    public Customer updateCurrentCustomer(
            String username,
            CustomerUpdateRequest request) {

        Customer customer = getCurrentCustomer(username);

        if (customerRepository.existsByEmailAndIdNot(
                request.getEmail(), customer.getId())) {

            throw new IllegalArgumentException(
                    "Bu email başqa müştəri tərəfindən istifadə olunur");
        }

        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        customer.setPhoneNumber(request.getPhoneNumber());

        return customerRepository.save(customer);
    }


    @Override
    public Customer getCurrentCustomer(String username) {
        return customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Bu istifadəçi üçün müştəri profili tapılmadı"));
    }


    @Override
    public void deleteCustomer(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Müştəri tapılmadı, id: " + id);
        }
        customerRepository.deleteById(id);
    }
}
