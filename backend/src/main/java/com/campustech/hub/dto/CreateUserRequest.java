package com.campustech.hub.dto;

import com.campustech.hub.model.Role;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.nio.charset.StandardCharsets;

public record CreateUserRequest(@NotBlank @Size(max = 120) String name,
                                @NotBlank @Email @Size(max = 254) String email,
                                @NotBlank @Size(min = 8, max = 72) String password,
                                @NotNull Role role) {
    @AssertTrue(message = "La contraseña debe tener como máximo 72 bytes en UTF-8")
    public boolean isPasswordLengthValid() {
        return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
