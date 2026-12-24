package com.rentacar.services;

import com.rentacar.dtos.ReviewCreateRequest;
import com.rentacar.models.Review;

import java.util.List;

public interface ReviewService {

    List<Review> getReviewsByCarId(Long carId);

    Double getAverageRatingByCarId(Long carId);

    Review createReview(Long carId, String username, ReviewCreateRequest request);

    void deleteReview(Long id);


}
