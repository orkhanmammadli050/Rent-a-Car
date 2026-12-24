package com.rentacar.controllers;

import com.rentacar.dtos.RentalCreateRequest;
import com.rentacar.dtos.RentalResponse;
import com.rentacar.enums.RentalStatus;
import com.rentacar.mappers.RentalMapper;
import com.rentacar.models.Rental;
import com.rentacar.services.RentalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/rentals")
@RequiredArgsConstructor
public class RentalController {

    private final RentalService rentalService;

    @GetMapping
    public ResponseEntity<List<RentalResponse>> getAllRentals(
            @RequestParam(required = false) RentalStatus status) {
        List<RentalResponse> responses = rentalService.getAllRentals(status)
                .stream()
                .map(RentalMapper::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/me")
    public ResponseEntity<List<RentalResponse>> getMyRentals(Principal principal) {
        List<RentalResponse> responses = rentalService.getMyRentals(principal.getName())
                .stream()
                .map(RentalMapper::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RentalResponse> getRentalById(@PathVariable Long id) {
        return ResponseEntity.ok(RentalMapper.toResponse(rentalService.getRentalById(id)));
    }


    @PostMapping
    public ResponseEntity<RentalResponse> createRental(
            @RequestParam Long carId,
            @Valid @RequestBody RentalCreateRequest request,
            Principal principal) {

        Rental savedRental = rentalService.createRental(
                carId,
                principal.getName(),
                request
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(RentalMapper.toResponse(savedRental));
    }


    @PutMapping("/{id}/complete")
    public ResponseEntity<RentalResponse> completeRental(@PathVariable Long id) {
        return ResponseEntity.ok(RentalMapper.toResponse(rentalService.completeRental(id)));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<RentalResponse> cancelRental(@PathVariable Long id, Principal principal) {
        return ResponseEntity.ok(RentalMapper.toResponse(rentalService.cancelRental(id, principal.getName())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRental(@PathVariable Long id) {
        rentalService.deleteRental(id);
        return ResponseEntity.noContent().build();
    }
}
