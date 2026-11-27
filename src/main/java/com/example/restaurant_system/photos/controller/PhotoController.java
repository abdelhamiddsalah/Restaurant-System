
package com.example.restaurant_system.photos.controller;

import com.example.restaurant_system.photos.entity.RestaurantPhoto;
import com.example.restaurant_system.photos.service.PhotoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/restaurants/{restaurantId}/photos")
@RequiredArgsConstructor
public class PhotoController {

    private final PhotoService photoService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public List<RestaurantPhoto> uploadPhotos(
            @PathVariable String restaurantId,
            @RequestParam("files") MultipartFile[] files
    ) throws IOException {

        return photoService.uploadPhotos(restaurantId, files);
    }

    @GetMapping
    public List<RestaurantPhoto> getRestaurantPhotos(
            @PathVariable String restaurantId
    ) {
        return photoService.getRestaurantPhotos(restaurantId);
    }
}
