package com.dumva.exam.global.constant;

public enum ExamStatus {
    /**
     * 임시 저장 (exam_drafts 테이블)
     */
    DRAFT,

    /**
     * 준비 중 - 응시자 등록 전 (exams 테이블, isConfirmed=false, 응시자
     0명)
     */
    CREATED,

    /**
     * 준비 중 - 응시자 등록 완료 (exams 테이블, isConfirmed=false, 응시자
     1명 이상)
     */
    PREPARING,

    /**
     * 예정됨 (시험 확정됨, 시작 전)
     */
    SCHEDULED,

    /**
     * 진행 중 (시험 진행 중)
     */
    IN_PROGRESS
}
