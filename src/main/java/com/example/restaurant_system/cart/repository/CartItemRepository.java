package com.example.restaurant_system.cart.repository;

import com.example.restaurant_system.cart.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface CartItemRepository extends JpaRepository<CartItem, UUID> {

    // بنستخدمه لما الـ Owner يحذف صنف من المنيو
    @Modifying
    @Query("DELETE FROM CartItem ci WHERE ci.menuItem.id = :menuItemId")
    void deleteByMenuItemId(@Param("menuItemId") UUID menuItemId);
}