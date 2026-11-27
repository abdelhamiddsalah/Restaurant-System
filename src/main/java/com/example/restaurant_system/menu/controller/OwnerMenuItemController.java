package com.example.restaurant_system.menu.controller;

import com.example.restaurant_system.menu.dto.AvailabilityRequest;
import com.example.restaurant_system.menu.dto.MenuItemRequest;
import com.example.restaurant_system.menu.dto.MenuItemResponse;
import com.example.restaurant_system.menu.service.MenuItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/owner/menu-items")
@RequiredArgsConstructor
public class OwnerMenuItemController {

    private final MenuItemService menuItemService;

    // الـ Owner يشوف كل الأصناف (حتى غير المتاحة)
    @GetMapping
    public ResponseEntity<Page<MenuItemResponse>> list(
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 10, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(menuItemService.searchForOwner(categoryId, search, pageable));
    }

    @PostMapping
    public ResponseEntity<MenuItemResponse> create(@Valid @RequestBody MenuItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(menuItemService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MenuItemResponse> update(@PathVariable UUID id,
                                                   @Valid @RequestBody MenuItemRequest request) {
        return ResponseEntity.ok(menuItemService.update(id, request));
    }

    @PatchMapping("/{id}/availability")
    public ResponseEntity<MenuItemResponse> setAvailability(@PathVariable UUID id,
                                                            @Valid @RequestBody AvailabilityRequest request) {
        return ResponseEntity.ok(menuItemService.setAvailability(id, request.available()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        menuItemService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MenuItemResponse> uploadImage(@PathVariable UUID id,
                                                        @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(menuItemService.uploadImage(id, file));
    }

    @DeleteMapping("/{id}/image")
    public ResponseEntity<MenuItemResponse> deleteImage(@PathVariable UUID id) {
        return ResponseEntity.ok(menuItemService.deleteImage(id));
    }
}