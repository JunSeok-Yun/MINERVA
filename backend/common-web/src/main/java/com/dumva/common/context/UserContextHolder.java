package com.dumva.common.context;

import com.dumva.common.exception.DumvaException;
import com.dumva.common.exception.ErrorCode;

public class UserContextHolder {
    private static final ThreadLocal<UserContext> CONTEXT = new ThreadLocal<>();

    public static void set(UserContext userContext) {
        CONTEXT.set(userContext);
    }

    public static String getUserRole() {
        UserContext context = CONTEXT.get();
        if (context == null) {
            throw new DumvaException(ErrorCode.USER_CONTEXT_UNAVAILABLE);
        }
        return context.userRole();
    }

    public static Long getUserId() {
        UserContext context = CONTEXT.get();
        if (context == null) {
            throw new DumvaException(ErrorCode.USER_CONTEXT_UNAVAILABLE);
        }
        return Long.parseLong(context.userId());
    }

    public static String getNickname() {
        UserContext context = CONTEXT.get();
        if (context == null) {
            throw new DumvaException(ErrorCode.USER_CONTEXT_UNAVAILABLE);
        }
        return context.nickname();
    }

    public static String getName() {
        UserContext context = CONTEXT.get();
        if (context == null) {
            throw new DumvaException(ErrorCode.USER_CONTEXT_UNAVAILABLE);
        }
        return context.name();
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
