package com.rentacar.mappers;

import com.rentacar.dtos.PhotoResponse;
import com.rentacar.models.Photo;

public class PhotoMapper {

    public static PhotoResponse toResponse(Photo photo) {
        return new PhotoResponse(photo.getId(), photo.getImageUrl());
    }
}
