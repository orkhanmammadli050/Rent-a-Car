package com.rentacar.services;

import com.rentacar.models.Photo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PhotoService {

    List<Photo> getPhotosByCarId(Long carId);

    Photo uploadPhoto(Long carId, MultipartFile file);

    void deletePhoto(Long carId, Long photoId);
}
