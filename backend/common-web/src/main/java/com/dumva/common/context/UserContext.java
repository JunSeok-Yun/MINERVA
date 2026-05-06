package com.dumva.common.context;

public record UserContext(
        String userId,
        String userRole,
        String nickname,
        String name
) {
}
