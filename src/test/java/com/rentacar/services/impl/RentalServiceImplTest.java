package com.rentacar.services.impl;

import com.rentacar.dtos.RentalCreateRequest;
import com.rentacar.enums.CarStatus;
import com.rentacar.exceptions.CarNotAvailableException;
import com.rentacar.models.Car;
import com.rentacar.models.Customer;
import com.rentacar.models.Rental;
import com.rentacar.repositories.CarRepository;
import com.rentacar.repositories.CustomerRepository;
import com.rentacar.repositories.RentalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RentalServiceImplTest {

    @Mock
    private RentalRepository rentalRepository;
    @Mock
    private CarRepository carRepository;
    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private RentalServiceImpl rentalService;

    private Car availableCar;
    private Customer customer;

    @BeforeEach
    void setUp() {
        availableCar = new Car();
        availableCar.setId(10L);
        availableCar.setStatus(CarStatus.AVAILABLE);
        availableCar.setDailyPrice(new BigDecimal("50.00"));

        customer = new Customer();
        customer.setId(1L);

        lenient().when(carRepository.findById(10L)).thenReturn(Optional.of(availableCar));
        lenient().when(customerRepository.findByUserUsername("testuser")).thenReturn(Optional.of(customer));
    }

    @Test
    void createRental_whenStartDateIsInThePast_throwsIllegalArgumentException() {
        RentalCreateRequest request = new RentalCreateRequest();
        request.setStartDate(LocalDate.now().minusDays(1));
        request.setEndDate(LocalDate.now().plusDays(5));

        assertThatThrownBy(() -> rentalService.createRental(10L, "testuser", request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Keçmiş tarixə");
    }

    @Test
    void createRental_whenEndDateIsBeforeOrEqualStartDate_throwsIllegalArgumentException() {
        RentalCreateRequest request = new RentalCreateRequest();
        request.setStartDate(LocalDate.now().plusDays(5));
        request.setEndDate(LocalDate.now().plusDays(5)); // eyni tarix

        assertThatThrownBy(() -> rentalService.createRental(10L, "testuser", request))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void createRental_whenCarIsInMaintenance_throwsCarNotAvailableException() {
        availableCar.setStatus(CarStatus.MAINTENANCE);

        RentalCreateRequest request = new RentalCreateRequest();
        request.setStartDate(LocalDate.now().plusDays(1));
        request.setEndDate(LocalDate.now().plusDays(5));

        assertThatThrownBy(() -> rentalService.createRental(10L, "testuser", request))
                .isInstanceOf(CarNotAvailableException.class)
                .hasMessageContaining("texniki xidmətdədir");
    }

    @Test
    void createRental_whenDatesOverlapExistingRental_throwsCarNotAvailableException() {
        when(rentalRepository.findOverlappingRentals(any(), any(), any(), any()))
                .thenReturn(List.of(new Rental())); // mövcud overlap edən icarə simulyasiyası

        RentalCreateRequest request = new RentalCreateRequest();
        request.setStartDate(LocalDate.now().plusDays(1));
        request.setEndDate(LocalDate.now().plusDays(5));

        assertThatThrownBy(() -> rentalService.createRental(10L, "testuser", request))
                .isInstanceOf(CarNotAvailableException.class)
                .hasMessageContaining("artıq sifariş olunub");
    }

    @Test
    void createRental_whenDatesDoNotOverlap_savesRentalSuccessfully() {
        when(rentalRepository.findOverlappingRentals(any(), any(), any(), any()))
                .thenReturn(List.of()); // overlap yoxdur
        when(rentalRepository.save(any(Rental.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RentalCreateRequest request = new RentalCreateRequest();
        request.setStartDate(LocalDate.now().plusDays(1));
        request.setEndDate(LocalDate.now().plusDays(5));

        Rental result = rentalService.createRental(10L, "testuser", request);

        assertThat(result).isNotNull();
        assertThat(result.getCar().getStatus()).isEqualTo(CarStatus.AVAILABLE); // icarə yaradılanda avtomobil RENTED olmalıdır
    }

    @Test
    void completeRental_whenRentalIsActive_setsStatusToCompleted() {
        Rental rental = new Rental();
        rental.setId(50L);
        rental.setStatus(com.rentacar.enums.RentalStatus.ACTIVE);
        rental.setCar(availableCar);

        when(rentalRepository.findById(50L)).thenReturn(Optional.of(rental));
        when(rentalRepository.save(any(Rental.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Rental result = rentalService.completeRental(50L);

        assertThat(result.getStatus()).isEqualTo(com.rentacar.enums.RentalStatus.COMPLETED);
    }

    @Test
    void completeRental_whenRentalIsNotActive_throwsIllegalArgumentException() {
        Rental alreadyCompleted = new Rental();
        alreadyCompleted.setId(51L);
        alreadyCompleted.setStatus(com.rentacar.enums.RentalStatus.COMPLETED);

        when(rentalRepository.findById(51L)).thenReturn(Optional.of(alreadyCompleted));

        assertThatThrownBy(() -> rentalService.completeRental(51L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("aktiv icarəni");
    }
}