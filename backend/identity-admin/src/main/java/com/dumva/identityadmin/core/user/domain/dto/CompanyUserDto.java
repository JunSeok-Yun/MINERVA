package com.dumva.identityadmin.core.user.domain.dto;

import com.dumva.identityadmin.core.user.domain.entity.Users;

public record CompanyUserDto(
        Long id,
        String email,
        String name,
        Users.Role role,
        String password
) {
    public static CompanyUserDto from(Users user) {
        return new CompanyUserDto(
                user.getId(),
                user.getCompanyProfile().getEmail(),
                user.getName(),
                user.getRole(),
                user.getPassword()
        );
    }
}
