
package com.curbco.api.service;

import com.curbco.api.dto.AddressRequest;
import com.curbco.api.dto.AddressResponse;
import com.curbco.api.model.Address;
import com.curbco.api.model.User;
import com.curbco.api.repository.AddressRepository;
import com.curbco.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<AddressResponse> getUserAddresses(Long userId) {
        return addressRepository
                .findAllByUserIdOrderByIsDefaultDescIdDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public AddressResponse createAddress(Long userId, AddressRequest request) {
        validateRequest(request);

        User user = getUser(userId);

        boolean isFirstAddress = addressRepository
                .findByUserIdAndIsDefaultTrue(userId)
                .isEmpty();

        Address address = Address.builder()
                .user(user)
                .label(request.label().trim())
                .recipientName(request.recipientName().trim())
                .phone(request.phone().trim())
                .addressLine(request.addressLine().trim())
                .neighborhood(request.neighborhood().trim())
                .additionalInfo(cleanOptional(request.additionalInfo()))
                .city(request.city().trim())
                .department(request.department().trim())
                .postalCode(cleanOptional(request.postalCode()))
                .isDefault(isFirstAddress)
                .build();

        return toResponse(addressRepository.save(address));
    }

    public AddressResponse updateAddress(
            Long userId,
            Long addressId,
            AddressRequest request
    ) {
        validateRequest(request);

        Address address = getAddress(addressId, userId);

        address.setLabel(request.label().trim());
        address.setRecipientName(request.recipientName().trim());
        address.setPhone(request.phone().trim());
        address.setAddressLine(request.addressLine().trim());
        address.setNeighborhood(request.neighborhood().trim());
        address.setAdditionalInfo(cleanOptional(request.additionalInfo()));
        address.setCity(request.city().trim());
        address.setDepartment(request.department().trim());
        address.setPostalCode(cleanOptional(request.postalCode()));

        return toResponse(addressRepository.save(address));
    }

    public void deleteAddress(Long userId, Long addressId) {
        Address address = getAddress(addressId, userId);
        boolean wasDefault = Boolean.TRUE.equals(address.getIsDefault());

        addressRepository.delete(address);

        if (wasDefault) {
            List<Address> remainingAddresses =
                    addressRepository
                            .findAllByUserIdOrderByIsDefaultDescIdDesc(userId);

            if (!remainingAddresses.isEmpty()) {
                Address newDefault = remainingAddresses.get(0);
                newDefault.setIsDefault(true);
                addressRepository.save(newDefault);
            }
        }
    }

    public AddressResponse setDefaultAddress(Long userId, Long addressId) {
        Address address = getAddress(addressId, userId);

        addressRepository.findByUserIdAndIsDefaultTrue(userId)
                .filter(current -> !current.getId().equals(addressId))
                .ifPresent(current -> {
                    current.setIsDefault(false);
                    addressRepository.save(current);
                });

        address.setIsDefault(true);

        return toResponse(addressRepository.save(address));
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"
                ));
    }

    private Address getAddress(Long addressId, Long userId) {
        return addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Dirección no encontrada"
                ));
    }

    private void validateRequest(AddressRequest request) {
        if (request == null
                || isBlank(request.label())
                || isBlank(request.recipientName())
                || isBlank(request.phone())
                || isBlank(request.addressLine())
                || isBlank(request.neighborhood())
                || isBlank(request.city())
                || isBlank(request.department())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Completa todos los campos obligatorios"
            );
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String cleanOptional(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private AddressResponse toResponse(Address address) {
        return new AddressResponse(
                address.getId(),
                address.getLabel(),
                address.getRecipientName(),
                address.getPhone(),
                address.getAddressLine(),
                address.getNeighborhood(),
                address.getAdditionalInfo(),
                address.getCity(),
                address.getDepartment(),
                address.getPostalCode(),
                address.getIsDefault()
        );
    }
}
