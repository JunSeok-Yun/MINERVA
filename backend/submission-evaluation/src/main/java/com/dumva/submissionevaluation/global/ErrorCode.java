package com.dumva.submissionevaluation.global;

import com.dumva.common.response.BaseCode;
import lombok.Getter;

@Getter
public enum ErrorCode implements BaseCode {

    // === EXECUTOR ===
    EXECUTOR_SERVICE_UNAVAILABLE(503, "EXECUTOR를 이용할 수 없습니다."),
    EXECUTOR_START_FAILED(500, "EXECUTOR를 시작할 수 없습니다."),
    EXECUTOR_END_FAILED(500, "EXECUTOR를 종료할 수 없습니다."),
    ENTRYPOINT_NOT_FOUND(400, "자바 프로젝트 진입점이 설정되지 않았습니다."),
    UNMATCHED_EXECUTOR(500, "잘못된 타입의 executor가 선택되었습니다."),
    UNAVAILABLE_RUNTIME(500, "제공하지 않는 런타임 환경입니다."),
    PROCESS_EXCEPTION(500, "프로그램 실행중 오류가 발생했습니다"),

    // === GMS ===
    GMS_INVALID_RESPONSE(502, "GMS 응답이 올바르지 않습니다"),
    GMS_INVALID_RESPONSE_FORMAT(502, "GMS 응답 형식이 올바르지 않습니다"),
    GMS_SERVICE_UNAVAILABLE(503, "GMS 서비스를 이용할 수 없습니다"),

    // === PROBLEM ===
    PROBLEM_NOT_FOUND(404, "문제를 찾을 수 없습니다"),
    PROBLEM_SERVICE_UNAVAILABLE(503, "Problem 서비스를 이용할 수 없습니다"),

    // === SUBMISSION ===
    SUBMISSION_NOT_FOUND(404, "제출 내역을 찾을 수 없습니다"),
    CODE_REVIEW_RESULT_NOT_FOUND(404, "코드 리뷰 결과를 찾을 수 없습니다"),
    UNRESOLVED_PROBLEM(403, "사용자가 해결하지 않은 문제입니다."),

    // === REDIS ===
    REDIS_OPERATION_FAILED(500, "Redis 작업 중 오류가 발생했습니다"),
    REDIS_SERVICE_UNAVAILABLE(503, "Redis를 이용할 수 없습니다"),
    ;

    private final int status;
    private final String message;

    ErrorCode(int status, String message) {
        this.status = status;
        this.message = message;
    }
}
