package com.rentacar.mappers;

import com.rentacar.dtos.ReviewResponse;
import com.rentacar.models.Review;

public class ReviewMapper {
    public static ReviewResponse toResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getCar().getBrand(),
                review.getCar().getModel(),
                review.getCustomer().getFirstName() + " " + review.getCustomer().getLastName(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt()
        );
    }
}
