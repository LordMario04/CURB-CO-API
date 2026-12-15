
package com.curbco.api.dto;

import java.util.List;

public record CheckoutRequest(
        Long addressId,
        List<Item> items
) {
    public record Item(
            Long productId,
            int quantity
    ) {}
}
