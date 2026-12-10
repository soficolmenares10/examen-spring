package com.campustech.hub.service;

import com.campustech.hub.dto.CreateUserRequest;
import com.campustech.hub.dto.UserResponse;
import com.campustech.hub.model.User;
import com.campustech.hub.repository.UserRepository;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository users;
    private final PasswordEncoder passwords;

    public UserService(UserRepository users, PasswordEncoder passwords) {
        this.users = users;
        this.passwords = passwords;
    }

    @Transactional
    public UserResponse create(CreateUserRequest request) {
        User user = users.save(new User(request.name().strip(), normalizeEmail(request.email()),
                passwords.encode(request.password()), request.role()));
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }

    public static String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
