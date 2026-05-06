package com.dumva.problem.core.problem.application.dto.query;


import java.util.List;

public record ProblemOffsetPageResponse<T>(
        List<T> contents,
        int currentPage,
        int totalPages,
        long totalElements,
        int size,
        boolean hasNext,
        boolean hasPrevious
) {
    public static <T> ProblemOffsetPageResponse of(
            List<T> contents,
            int currentPage,
            int totalPages,
            long totalElements,
            int size,
            boolean hasNext,
            boolean hasPrevious
    ) {
        return new ProblemOffsetPageResponse<>(
                contents,
                currentPage,
                totalPages,
                totalElements,
                size,
                hasNext,
                hasPrevious
        );
    }
}
