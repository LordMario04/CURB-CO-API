
package com.curbco.api.service;

import com.curbco.api.dto.UpdateProfileRequest;
import com.curbco.api.dto.UserResponse;
import com.curbco.api.model.User;
import com.curbco.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final JwtService jwtService;

    public UserResponse updateProfile(
            Long userId,
            UpdateProfileRequest request
    ) {

        // Buscar al usuario autenticado en la base de datos
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("Usuario no encontrado")
                );

        // Validar campos obligatorios
        if (request.getFirstName() == null ||
                request.getFirstName().isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }

        if (request.getLastName() == null ||
                request.getLastName().isBlank()) {
            throw new IllegalArgumentException("El apellido es obligatorio.");
        }

        if (request.getEmail() == null ||
                request.getEmail().isBlank()) {
            throw new IllegalArgumentException("El correo es obligatorio.");
        }

        // Normalizar datos
        String firstName = request.getFirstName().trim();
        String lastName = request.getLastName().trim();
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        // Validar formato básico del correo
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("El formato del correo no es válido.");
        }

        // Comprobar que el correo no pertenezca a otro usuario
        if (!email.equalsIgnoreCase(user.getEmail()) &&
                userRepository.existsByEmail(email)) {
            throw new RuntimeException("Este correo ya está registrado.");
        }

        // Actualizar información
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);

        // Guardar cambios en PostgreSQL
        User updatedUser = userRepository.save(user);

        // Generar nuevo JWT con el correo actualizado
        String newToken = jwtService.generateToken(updatedUser);

        // Retornar información actualizada
        return new UserResponse(
                newToken,
                updatedUser.getFirstName(),
                updatedUser.getLastName(),
                updatedUser.getEmail()
        );
    }
}
