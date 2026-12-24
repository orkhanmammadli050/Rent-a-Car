package com.rentacar.services.impl;

import com.rentacar.dtos.CustomerUpdateRequest;
import com.rentacar.exceptions.ResourceNotFoundException;
import com.rentacar.models.Customer;
import com.rentacar.repositories.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerServiceImpl customerService;

    private Customer customer;
    private CustomerUpdateRequest request;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId(1L);
        customer.setEmail("eski@mail.com");

        request = new CustomerUpdateRequest();
        request.setFirstName("Orxan");
        request.setLastName("Əliyev");
        request.setPhoneNumber("+994501234567");

        lenient().when(customerRepository.findByUserUsername("testuser")).thenReturn(Optional.of(customer));
    }

    @Test
    void updateCurrentCustomer_whenEmailBelongsToAnotherCustomer_throwsIllegalArgumentException() {
        request.setEmail("basqasinin@mail.com");
        when(customerRepository.existsByEmailAndIdNot("basqasinin@mail.com", 1L)).thenReturn(true);

        assertThatThrownBy(() -> customerService.updateCurrentCustomer("testuser", request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("başqa müştəri tərəfindən istifadə olunur");
    }

    @Test
    void updateCurrentCustomer_whenEmailIsOwnUnchangedEmail_updatesSuccessfully() {
        request.setEmail("eski@mail.com"); // öz email-ini saxlayır
        when(customerRepository.existsByEmailAndIdNot("eski@mail.com", 1L)).thenReturn(false);
        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Customer result = customerService.updateCurrentCustomer("testuser", request);

        assertThat(result.getEmail()).isEqualTo("eski@mail.com");
        assertThat(result.getFirstName()).isEqualTo("Orxan");
    }

    @Test
    void getCurrentCustomer_whenCustomerNotFound_throwsResourceNotFoundException() {
        when(customerRepository.findByUserUsername("naməlum")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.getCurrentCustomer("naməlum"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}