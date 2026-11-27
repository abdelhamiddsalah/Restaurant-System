package com.example.restaurant_system.cart.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(
        List<CartItemResponse> items,
        int totalItems,                 // مجموع الكميات (للمتاح بس)
        BigDecimal totalPrice,          // إجمالي الأصناف المتاحة بس
        boolean hasUnavailableItems     // الـ Frontend يعرض تحذير
) {}