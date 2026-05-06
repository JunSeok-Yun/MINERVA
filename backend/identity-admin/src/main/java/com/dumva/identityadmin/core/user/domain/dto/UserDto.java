package com.dumva.identityadmin.core.user.domain.dto;

import com.dumva.identityadmin.core.user.domain.entity.Users;

public record UserDto(
        Long id,
        String email,
        String name,
        Users.Role role
) {
    public static UserDto from(Users user) {
        return new UserDto(user.getId(), user.getLearnerProfile().getEmail(), user.getName(), user.getRole());
    }
}