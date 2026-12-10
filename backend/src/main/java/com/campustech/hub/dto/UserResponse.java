package com.campustech.hub.dto;

import com.campustech.hub.model.Role;

public record UserResponse(Long id, String name, String email, Role role) {
}
