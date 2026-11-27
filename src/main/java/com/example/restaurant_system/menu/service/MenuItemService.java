package com.example.restaurant_system.menu.service;

import com.example.restaurant_system.cart.repository.CartItemRepository;
import com.example.restaurant_system.exception.ResourceNotFoundException;
import com.example.restaurant_system.menu.dto.MenuItemRequest;
import com.example.restaurant_system.menu.dto.MenuItemResponse;
import com.example.restaurant_system.menu.entity.Category;
import com.example.restaurant_system.menu.entity.MenuItem;
import com.example.restaurant_system.menu.repository.CategoryRepository;
import com.example.restaurant_system.menu.repository.MenuItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MenuItemService {

    private static final String IMAGE_FOLDER = "restaurant/menu-items";

    private final MenuItemRepository menuItemRepository;
    private final CategoryRepository categoryRepository;
    private final ImageStorageService imageStorageService;
    private final CartItemRepository cartItemRepository;   // ← ضيفه مع باقي الـ dependencies

    // ========== للعميل (Public) ==========

    @Transactional(readOnly = true)
    public Page<MenuItemResponse> search(UUID categoryId, String search, Pageable pageable) {
        String term = (search == null) ? "" : search.trim();
        // العميل يشوف المتاح بس
        return menuItemRepository.search(categoryId, term, true, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public MenuItemResponse getById(UUID id) {
        return toResponse(findById(id));
    }

    // ========== للـ Owner ==========

    // الـ Owner يشوف الكل (المتاح وغير المتاح)
    @Transactional(readOnly = true)
    public Page<MenuItemResponse> searchForOwner(UUID categoryId, String search, Pageable pageable) {
        String term = (search == null) ? "" : search.trim();
        return menuItemRepository.search(categoryId, term, false, pageable)
                .map(this::toResponse);
    }

    @Transactional
    public MenuItemResponse create(MenuItemRequest request) {
        Category category = findCategory(request.categoryId());

        MenuItem item = new MenuItem();
        apply(item, request, category);
        item.setAvailable(request.available() == null || request.available());

        return toResponse(menuItemRepository.save(item));
    }

    @Transactional
    public MenuItemResponse update(UUID id, MenuItemRequest request) {
        MenuItem item = findById(id);
        Category category = findCategory(request.categoryId());

        apply(item, request, category);
        if (request.available() != null) {
            item.setAvailable(request.available());
        }

        return toResponse(menuItemRepository.save(item));
    }

    @Transactional
    public MenuItemResponse setAvailability(UUID id, boolean available) {
        MenuItem item = findById(id);
        item.setAvailable(available);
        return toResponse(menuItemRepository.save(item));
    }

    @Transactional
    public void delete(UUID id) {
        MenuItem item = findById(id);
        String publicId = item.getImagePublicId();

        cartItemRepository.deleteByMenuItemId(id);   // ← جديد: امسحه من كل السلات
        menuItemRepository.delete(item);
        imageStorageService.delete(publicId);
    }

    // ========== الصور ==========

    @Transactional
    public MenuItemResponse uploadImage(UUID id, MultipartFile file) {
        MenuItem item = findById(id);

        ImageStorageService.UploadedImage uploaded =
                imageStorageService.upload(file, IMAGE_FOLDER);

        String oldPublicId = item.getImagePublicId();
        item.setImageUrl(uploaded.url());
        item.setImagePublicId(uploaded.publicId());
        MenuItem saved = menuItemRepository.save(item);

        imageStorageService.delete(oldPublicId);   // امسح القديمة بعد نجاح الحفظ
        return toResponse(saved);
    }

    @Transactional
    public MenuItemResponse deleteImage(UUID id) {
        MenuItem item = findById(id);

        String oldPublicId = item.getImagePublicId();
        item.setImageUrl(null);
        item.setImagePublicId(null);
        MenuItem saved = menuItemRepository.save(item);

        imageStorageService.delete(oldPublicId);
        return toResponse(saved);
    }

    // ========== Helpers ==========

    // الصورة مش هنا: بتتغير بس من endpoint الرفع
    private void apply(MenuItem item, MenuItemRequest request, Category category) {
        item.setName(request.name().trim());
        item.setDescription(blankToNull(request.description()));
        item.setPrice(request.price());
        item.setCategory(category);
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private MenuItem findById(UUID id) {
        return menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MenuItem", "id", id));
    }

    private Category findCategory(UUID id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
    }

    private MenuItemResponse toResponse(MenuItem item) {
        return new MenuItemResponse(
                item.getId(),
                item.getName(),
                item.getDescription(),
                item.getPrice(),
                item.getImageUrl(),
                item.isAvailable(),
                item.getCategory().getId(),
                item.getCategory().getName()
        );
    }
}