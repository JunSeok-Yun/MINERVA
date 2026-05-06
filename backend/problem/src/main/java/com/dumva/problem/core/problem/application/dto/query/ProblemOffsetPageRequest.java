package com.dumva.problem.core.problem.application.dto.query;

public record ProblemOffsetPageRequest(
        Integer page,
        Integer size
) {
    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 20;
    private static final int MAX_SIZE = 100;

    public ProblemOffsetPageRequest {
        page = normalizePage(page);
        size = normalizeSize(size);
    }

    private static int normalizePage(Integer page) {
        if (page == null || page < 0) {
            return DEFAULT_PAGE;
        }
        return page;
    }

    private static int normalizeSize(Integer size) {
        if (size == null || size < 1) {
            return DEFAULT_SIZE;
        }
        return Math.min(size, MAX_SIZE);
    }

    public int pageSize() {
        return size;
    }

    public int offset() {
        return page * size;
    }
}
