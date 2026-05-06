package com.dumva.examsubeval.global;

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
    FAILED_IO_STREAM(500, "EXECUTOR의 입출력 처리에 오류가 발생했습니다."),

    // === EXTERNAL ===
    EXTERNAL_EXCEPTION(503, "외부 API 요청에 실패했습니다."),

    // === GRADING ===
    PROBLEM_GRADING_NOT_FOUND(404, "문제 채점 정보를 찾을 수 없습니다"),
    CANDIDATE_EXAM_RESULT_NOT_FOUND(404, "응시자 시험 결과를 찾을 수 없습니다"),

    // === EXAM ===
    EXAM_ALREADY_EXISTS(400, "이미 존재하는 시험입니다"),
    EXAM_PROBLEM_SNAPSHOT_NOT_FOUND(404, "시험 문제 스냅샷을 찾을 수 없습니다"),
    PROBLEM_NOT_FOUND(404, "문제를 찾을 수 없습니다."),

    // === SUBMISSION ===
    SUBMISSION_ACCESS_DENIED(403, "본인의 제출물만 조회할 수 있습니다"),
    SUBMISSION_NOT_FOUND(404, "제출물을 찾을 수 없습니다"),
    PROBLEM_TYPE_MISMATCH(400, "요청한 제출물의 문제 유형이 일치하지 않습니다."),
    ;

    private final int status;
    private final String message;

    ErrorCode(int status, String message) {
        this.status = status;
        this.message = message;
    }
}
