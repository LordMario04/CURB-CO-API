
package com.curbco.api.dto;

public record AddressRequest(
        String label,
        String recipientName,
        String phone,
        String addressLine,
        String neighborhood,
        String additionalInfo,
        String city,
        String department,
        String postalCode
) {
}
