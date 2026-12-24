package com.rentacar.controllers;

import com.rentacar.dtos.PhotoResponse;
import com.rentacar.mappers.PhotoMapper;
import com.rentacar.models.Photo;
import com.rentacar.services.PhotoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/cars/{carId}/photos")
@RequiredArgsConstructor
public class PhotoController {

    private final PhotoService photoService;

    @GetMapping
    public ResponseEntity<List<PhotoResponse>> getPhotosByCarId(@PathVariable Long carId) {
        List<PhotoResponse> responses = photoService.getPhotosByCarId(carId)
                .stream()
                .map(PhotoMapper::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @PostMapping
    public ResponseEntity<PhotoResponse> uploadPhoto(
            @PathVariable Long carId,
            @RequestParam("file") MultipartFile file) {
        Photo photo = photoService.uploadPhoto(carId, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(PhotoMapper.toResponse(photo));
    }

    @DeleteMapping("/{photoId}")
    public ResponseEntity<Void> deletePhoto(@PathVariable Long carId, @PathVariable Long photoId) {
        photoService.deletePhoto(carId, photoId);
        return ResponseEntity.noContent().build();
    }
}