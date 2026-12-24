package com.rentacar.services.impl;

import com.rentacar.dtos.ReviewCreateRequest;
import com.rentacar.enums.RentalStatus;
import com.rentacar.models.Car;
import com.rentacar.models.Customer;
import com.rentacar.models.Review;
import com.rentacar.repositories.CarRepository;
import com.rentacar.repositories.CustomerRepository;
import com.rentacar.repositories.RentalRepository;
import com.rentacar.repositories.ReviewRepository;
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
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewServiceImplTest {

    @Mock
    private ReviewRepository reviewRepository;
    @Mock
    private CarRepository carRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private RentalRepository rentalRepository;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    private Car car;
    private Customer customer;
    private ReviewCreateRequest request;

    @BeforeEach
    void setUp() {
        car = new Car();
        car.setId(10L);

        customer = new Customer();
        customer.setId(1L);

        request = new ReviewCreateRequest();
        request.setRating(5);
        request.setComment("Çox yaxşı avtomobil idi");

        lenient().when(carRepository.findById(10L)).thenReturn(Optional.of(car));
        lenient().when(customerRepository.findByUserUsername("testuser")).thenReturn(Optional.of(customer));
    }

    @Test
    void createReview_whenNoCompletedRental_throwsIllegalArgumentException() {
        when(rentalRepository.existsByCarIdAndCustomerIdAndStatus(10L, 1L, RentalStatus.COMPLETED))
                .thenReturn(false);

        assertThatThrownBy(() -> reviewService.createReview(10L, "testuser", request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("icarəyə götürüb qaytarmalısınız");
    }

    @Test
    void createReview_whenAlreadyReviewed_throwsIllegalArgumentException() {
        when(rentalRepository.existsByCarIdAndCustomerIdAndStatus(10L, 1L, RentalStatus.COMPLETED))
                .thenReturn(true);
        when(reviewRepository.existsByCarIdAndCustomerId(10L, 1L))
                .thenReturn(true);

        assertThatThrownBy(() -> reviewService.createReview(10L, "testuser", request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("artıq bu avtomobilə rəy yazmısınız");
    }

    @Test
    void createReview_whenEligible_savesReviewSuccessfully() {
        when(rentalRepository.existsByCarIdAndCustomerIdAndStatus(10L, 1L, RentalStatus.COMPLETED))
                .thenReturn(true);
        when(reviewRepository.existsByCarIdAndCustomerId(10L, 1L))
                .thenReturn(false);
        when(reviewRepository.save(any(Review.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Review result = reviewService.createReview(10L, "testuser", request);

        assertThat(result).isNotNull();
        assertThat(result.getRating()).isEqualTo(5);
        assertThat(result.getCar()).isEqualTo(car);
        assertThat(result.getCustomer()).isEqualTo(customer);
    }
}