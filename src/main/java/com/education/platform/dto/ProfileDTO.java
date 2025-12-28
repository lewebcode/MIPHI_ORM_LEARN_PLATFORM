package com.education.platform.dto;

public record ProfileDTO(
        Long id,
        Long userId,
        String bio,
        String avatarUrl,
        String phone,
        String address
) {}

