
package com.curbco.api.controller;

import com.curbco.api.dto.UpdateProfileRequest;
import com.curbco.api.dto.UserResponse;
import com.curbco.api.model.User;
import com.curbco.api.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PutMapping("/me")
    public UserResponse updateProfile(
            @RequestBody UpdateProfileRequest request,
            Authentication authentication
    ) {

        // Obtener el usuario autenticado mediante JWT
        User authenticatedUser = (User) authentication.getPrincipal();

        return userService.updateProfile(
                authenticatedUser.getId(),
                request
        );
    }
}
