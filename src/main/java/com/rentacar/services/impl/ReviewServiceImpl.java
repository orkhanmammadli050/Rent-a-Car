package com.rentacar.services.impl;

import com.rentacar.dtos.ReviewCreateRequest;
import com.rentacar.enums.RentalStatus;
import com.rentacar.exceptions.ResourceNotFoundException;
import com.rentacar.models.Car;
import com.rentacar.models.Customer;
import com.rentacar.models.Review;
import com.rentacar.repositories.CarRepository;
import com.rentacar.repositories.CustomerRepository;
import com.rentacar.repositories.RentalRepository;
import com.rentacar.repositories.ReviewRepository;
import com.rentacar.services.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final CarRepository carRepository;
    private final CustomerRepository customerRepository;
    private final RentalRepository rentalRepository;

    @Override
    public List<Review> getReviewsByCarId(Long carId) {
        if (!carRepository.existsById(carId)) {
            throw new ResourceNotFoundException("Avtomobil tapılmadı, id: " + carId);
        }
        return reviewRepository.findByCarId(carId);
    }

    @Override
    public Double getAverageRatingByCarId(Long carId) {
        if (!carRepository.existsById(carId)) {
            throw new ResourceNotFoundException("Avtomobil tapılmadı, id: " + carId);
        }
        Double average = reviewRepository.findAverageRatingByCarId(carId);
        return average != null ? Math.round(average * 10.0) / 10.0 : 0.0;
    }


    @Override
    public Review createReview(
            Long carId,
            String username,
            ReviewCreateRequest request) {

        Car car = carRepository.findById(carId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Avtomobil tapılmadı"));

        Customer customer = customerRepository
                .findByUserUsername(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Müştəri tapılmadı"));

        boolean hasCompletedRental =
                rentalRepository.existsByCarIdAndCustomerIdAndStatus(
                        carId,
                        customer.getId(),
                        RentalStatus.COMPLETED
                );

        if (!hasCompletedRental) {
            throw new IllegalArgumentException(
                    "Rəy yazmaq üçün avtomobili icarəyə götürüb qaytarmalısınız");
        }

        if (reviewRepository.existsByCarIdAndCustomerId(carId, customer.getId())) {
            throw new IllegalArgumentException(
                    "Siz artıq bu avtomobilə rəy yazmısınız");
        }

        Review review = new Review();
        review.setCar(car);
        review.setCustomer(customer);
        review.setRating(request.getRating());
        review.setComment(request.getComment());

        return reviewRepository.save(review);
    }


    @Override
    public void deleteReview(Long id) {
        if (!reviewRepository.existsById(id)) {
            throw new ResourceNotFoundException("Rəy tapılmadı, id: " + id);
        }
        reviewRepository.deleteById(id);
    }

}
