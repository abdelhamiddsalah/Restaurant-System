package com.example.restaurant_system.menu.repository;

import com.example.restaurant_system.menu.entity.MenuItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface MenuItemRepository extends JpaRepository<MenuItem, UUID> {

    boolean existsByCategoryId(UUID categoryId);

    // categoryId و search اختياريين. لو null بيتجاهلوا.
    @Query("""
            SELECT m FROM MenuItem m
            WHERE (:categoryId IS NULL OR m.category.id = :categoryId)
              AND LOWER(m.name) LIKE LOWER(CONCAT('%', :search, '%'))
              AND (:onlyAvailable = false OR m.available = true)
            """)
    Page<MenuItem> search(@Param("categoryId") UUID categoryId,
                          @Param("search") String search,
                          @Param("onlyAvailable") boolean onlyAvailable,
                          Pageable pageable);
}