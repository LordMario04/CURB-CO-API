
package com.curbco.api.controller;

import com.curbco.api.dto.AddressRequest;
import com.curbco.api.dto.AddressResponse;
import com.curbco.api.model.User;
import com.curbco.api.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @GetMapping
    public List<AddressResponse> getAddresses(
            Authentication authentication
    ) {
        User user = (User) authentication.getPrincipal();

        return addressService.getUserAddresses(user.getId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AddressResponse createAddress(
            @RequestBody AddressRequest request,
            Authentication authentication
    ) {
        User user = (User) authentication.getPrincipal();

        return addressService.createAddress(user.getId(), request);
    }

    @PutMapping("/{id}")
    public AddressResponse updateAddress(
            @PathVariable Long id,
            @RequestBody AddressRequest request,
            Authentication authentication
    ) {
        User user = (User) authentication.getPrincipal();

        return addressService.updateAddress(
                user.getId(),
                id,
                request
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAddress(
            @PathVariable Long id,
            Authentication authentication
    ) {
        User user = (User) authentication.getPrincipal();

        addressService.deleteAddress(user.getId(), id);
    }

    @PatchMapping("/{id}/default")
    public AddressResponse setDefaultAddress(
            @PathVariable Long id,
            Authentication authentication
    ) {
        User user = (User) authentication.getPrincipal();

        return addressService.setDefaultAddress(
                user.getId(),
                id
        );
    }
}
