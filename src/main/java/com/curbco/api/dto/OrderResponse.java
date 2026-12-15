package com.curbco.api.dto;

import com.curbco.api.model.Order;
import com.curbco.api.model.OrderItem;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record OrderResponse(
        Long id,
        String reference,
        String status,
        Long totalCents,
        LocalDateTime createdAt,
        String recipientName,
        String phone,
        String addressLine,
        String neighborhood,
        String additionalInfo,
        String city,
        String department,
        String postalCode,
        List<OrderItemResponse> items
) {
    public static OrderResponse from(Order order) {
        return from(order, Map.of());
    }

    public static OrderResponse from(
            Order order,
            Map<Long, String> fallbackImages
    ) {
        return new OrderResponse(
                order.getId(),
                order.getReference(),
                order.getStatus().name(),
                order.getTotalCents(),
                order.getCreatedAt(),
                order.getRecipientName(),
                order.getPhone(),
                order.getAddressLine(),
                order.getNeighborhood(),
                order.getAdditionalInfo(),
                order.getCity(),
                order.getDepartment(),
                order.getPostalCode(),
                order.getItems()
                        .stream()
                        .map(item -> toItemResponse(item, fallbackImages))
                        .toList()
        );
    }

    private static OrderItemResponse toItemResponse(
            OrderItem item,
            Map<Long, String> fallbackImages
    ) {
        String image = item.getImage();

        if (image == null || image.isBlank()) {
            image = fallbackImages.get(item.getProductId());
        }

        return new OrderItemResponse(
                item.getId(),
                item.getProductId(),
                item.getTitle(),
                image,
                item.getUnitPriceCents(),
                item.getQuantity(),
                item.getUnitPriceCents() * item.getQuantity()
        );
    }
}