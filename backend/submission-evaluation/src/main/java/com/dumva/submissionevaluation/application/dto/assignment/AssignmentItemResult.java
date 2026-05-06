package com.dumva.submissionevaluation.application.dto.assignment;

/**
 * 과제 테스트 개별 항목 테스트 결과
 * @param testNumber 테스트 번호
 * @param passed     해당 테스트 통과 여부
 * @param message    테스트 실행 결과 메시지 (성공 시: "성공", 실패 시: 에러 정보)
 */
public record AssignmentItemResult(
        int testNumber,
        boolean passed,
        String message
) {
    public static AssignmentItemResult of(int testNumber, boolean passed, String message) {
        return new AssignmentItemResult(testNumber, passed, message);
    }
}
