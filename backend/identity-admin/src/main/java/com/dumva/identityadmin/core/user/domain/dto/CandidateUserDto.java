package com.dumva.identityadmin.core.user.domain.dto;

import com.dumva.identityadmin.core.user.domain.entity.Users;

public record CandidateUserDto(
        Long id,
        String email,
        String name,
        Users.Role role,
        String password,
        Long examId
) {
    public static CandidateUserDto from(Users user) {
        return new CandidateUserDto(
                user.getId(),
                user.getCandidateProfile().getEmail(),
                user.getName(),
                user.getRole(),
                user.getPassword(),
                user.getCandidateProfile().getExamId()
        );
    }
}
