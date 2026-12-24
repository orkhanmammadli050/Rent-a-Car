package com.rentacar.services.impl;

import com.rentacar.exceptions.ResourceNotFoundException;
import com.rentacar.models.Car;
import com.rentacar.models.Photo;
import com.rentacar.repositories.CarRepository;
import com.rentacar.repositories.PhotoRepository;
import com.rentacar.storage.FileStorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PhotoServiceImplTest {

    @Mock
    private PhotoRepository photoRepository;

    @Mock
    private CarRepository carRepository;

    @Mock
    private FileStorageService fileStorageService;

    @InjectMocks
    private PhotoServiceImpl photoService;

    private Car car;

    @BeforeEach
    void setUp() {
        car = new Car();
        car.setId(1L);
    }

    @Test
    void getPhotosByCarId_whenCarNotFound_throwsResourceNotFoundException() {
        when(carRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> photoService.getPhotosByCarId(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getPhotosByCarId_whenCarExists_returnsPhotos() {
        Photo photo = new Photo();
        photo.setId(1L);
        when(carRepository.existsById(1L)).thenReturn(true);
        when(photoRepository.findByCarId(1L)).thenReturn(List.of(photo));

        List<Photo> result = photoService.getPhotosByCarId(1L);

        assertThat(result).hasSize(1);
    }

    @Test
    void uploadPhoto_whenCarNotFound_throwsResourceNotFoundExceptionBeforeStoringFile() {
        MultipartFile file = new MockMultipartFile("file", "car.jpg", "image/jpeg", new byte[]{1, 2, 3});
        when(carRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> photoService.uploadPhoto(99L, file))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(fileStorageService, never()).storeFile(any());
    }

    @Test
    void uploadPhoto_whenCarExists_savesPhotoWithReturnedUrl() {
        MultipartFile file = new MockMultipartFile("file", "car.jpg", "image/jpeg", new byte[]{1, 2, 3});
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));
        when(fileStorageService.storeFile(file)).thenReturn("/uploads/cars/abc.jpg");
        when(photoRepository.save(any(Photo.class))).thenAnswer(inv -> inv.getArgument(0));

        Photo result = photoService.uploadPhoto(1L, file);

        assertThat(result.getImageUrl()).isEqualTo("/uploads/cars/abc.jpg");
        assertThat(result.getCar()).isEqualTo(car);
    }

    @Test
    void deletePhoto_whenPhotoNotFound_throwsResourceNotFoundException() {
        when(photoRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> photoService.deletePhoto(1L, 5L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deletePhoto_whenPhotoBelongsToAnotherCar_throwsResourceNotFoundException() {
        Car otherCar = new Car();
        otherCar.setId(2L);
        Photo photo = new Photo();
        photo.setId(5L);
        photo.setCar(otherCar);

        when(photoRepository.findById(5L)).thenReturn(Optional.of(photo));

        assertThatThrownBy(() -> photoService.deletePhoto(1L, 5L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("aid deyil");

        verify(photoRepository, never()).delete(any());
    }

    @Test
    void deletePhoto_whenPhotoBelongsToCorrectCar_deletesSuccessfully() {
        Photo photo = new Photo();
        photo.setId(5L);
        photo.setCar(car);

        when(photoRepository.findById(5L)).thenReturn(Optional.of(photo));

        photoService.deletePhoto(1L, 5L);

        verify(photoRepository).delete(photo);
    }
}