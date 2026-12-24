package com.rentacar.controllers;

import com.rentacar.dtos.ReviewCreateRequest;
import com.rentacar.dtos.ReviewResponse;
import com.rentacar.mappers.ReviewMapper;
import com.rentacar.models.Review;
import com.rentacar.services.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping("/car/{carId}")
    public ResponseEntity<List<ReviewResponse>> getReviewsByCarId(@PathVariable Long carId) {
        List<ReviewResponse> responses = reviewService.getReviewsByCarId(carId)
                .stream()
                .map(ReviewMapper::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/car/{carId}/average-rating")
    public ResponseEntity<Double> getAverageRating(@PathVariable Long carId) {
        return ResponseEntity.ok(reviewService.getAverageRatingByCarId(carId));
    }


    @PostMapping
    public ResponseEntity<ReviewResponse> createReview(
            @RequestParam Long carId,
            @Valid @RequestBody ReviewCreateRequest request,
            java.security.Principal principal) {

        Review savedReview = reviewService.createReview(
                carId,
                principal.getName(),
                request
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ReviewMapper.toResponse(savedReview));
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long id) {
        reviewService.deleteReview(id);
        return ResponseEntity.noContent().build();
    }
}
