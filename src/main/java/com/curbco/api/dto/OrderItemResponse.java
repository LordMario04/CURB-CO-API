package com.curbco.api.dto;

import com.curbco.api.model.OrderItem;

public record OrderItemResponse(
        Long id,
        Long productId,
        String title,
        String image,
        Long unitPriceCents,
        int quantity,
        Long subtotalCents
) {
    public static OrderItemResponse from(OrderItem item) {
        return new OrderItemResponse(
                item.getId(),
                item.getProductId(),
                item.getTitle(),
                item.getImage(),
                item.getUnitPriceCents(),
                item.getQuantity(),
                item.getUnitPriceCents() * item.getQuantity()
        );
    }
}