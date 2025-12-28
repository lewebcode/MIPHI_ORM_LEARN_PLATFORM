package com.education.platform.dto;

import com.education.platform.entity.User;

public record UserDTO(
        Long id,
        String name,
        String email,
        User.UserRole role
) {
}

