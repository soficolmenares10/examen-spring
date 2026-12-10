package com.campustech.hub.config;

import com.campustech.hub.dto.CreateUserRequest;
import com.campustech.hub.model.Role;
import com.campustech.hub.repository.UserRepository;
import com.campustech.hub.service.UserService;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    private final UserRepository users;
    private final UserService userService;
    private final Validator validator;
    private final CreateUserRequest admin;

    public DataInitializer(UserRepository users, UserService userService, Validator validator,
                           @Value("${app.admin.name}") String name, @Value("${app.admin.email}") String email,
                           @Value("${app.admin.password}") String password) {
        this.users = users;
        this.userService = userService;
        this.validator = validator;
        admin = new CreateUserRequest(name, email, password, Role.ADMIN);
    }

    @Override
    public void run(String... args) {
        String email = UserService.normalizeEmail(admin.email());
        var existing = users.findByEmail(email);
        if (existing.isPresent()) {
            if (existing.get().getRole() != Role.ADMIN) {
                throw new IllegalStateException("ADMIN_EMAIL pertenece a un usuario sin rol ADMIN");
            }
            return;
        }
        if (!validator.validate(admin).isEmpty()) {
            throw new IllegalStateException("Configura ADMIN_NAME, ADMIN_EMAIL y ADMIN_PASSWORD válidos para crear el administrador inicial");
        }
        try {
            userService.create(admin);
        } catch (DataIntegrityViolationException ex) {
            // Another instance may have created the same initial account.
            if (users.findByEmail(email).filter(user -> user.getRole() == Role.ADMIN).isEmpty()) {
                throw ex;
            }
        }
    }
}
