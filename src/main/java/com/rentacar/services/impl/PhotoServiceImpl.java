package com.rentacar.services.impl;

import com.rentacar.exceptions.ResourceNotFoundException;
import com.rentacar.models.Car;
import com.rentacar.models.Photo;
import com.rentacar.repositories.CarRepository;
import com.rentacar.repositories.PhotoRepository;
import com.rentacar.services.PhotoService;
import com.rentacar.storage.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PhotoServiceImpl implements PhotoService {

    private final PhotoRepository photoRepository;
    private final CarRepository carRepository;
    private final FileStorageService fileStorageService;

    @Override
    public List<Photo> getPhotosByCarId(Long carId) {
        if (!carRepository.existsById(carId)) {
            throw new ResourceNotFoundException("Avtomobil tapılmadı, id: " + carId);
        }
        return photoRepository.findByCarId(carId);
    }

    @Override
    public Photo uploadPhoto(Long carId, MultipartFile file) {
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new ResourceNotFoundException("Avtomobil tapılmadı, id: " + carId));

        String imageUrl = fileStorageService.storeFile(file);

        Photo photo = new Photo();
        photo.setImageUrl(imageUrl);
        photo.setCar(car);

        return photoRepository.save(photo);
    }

    @Override
    public void deletePhoto(Long carId, Long photoId) {
        Photo photo = photoRepository.findById(photoId)
                .orElseThrow(() -> new ResourceNotFoundException("Şəkil tapılmadı, id: " + photoId));

        if (!photo.getCar().getId().equals(carId)) {
            throw new ResourceNotFoundException("Bu şəkil göstərilən avtomobilə aid deyil");
        }

        photoRepository.delete(photo);
    }
}
