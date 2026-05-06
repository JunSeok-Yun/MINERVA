package com.dumva.exam.global.constant;

public enum ProblemType {
    DEBUGGING, ASSIGNMENT, INTENT, CODE_REVIEW;

    public String toGradingType() {
        return switch (this) {
            case DEBUGGING -> "DEBUG";
            case ASSIGNMENT -> "ASSIGNMENT";
            case INTENT -> "INTENT";
            case CODE_REVIEW -> "CODE_REVIEW";
        };
    }
}
