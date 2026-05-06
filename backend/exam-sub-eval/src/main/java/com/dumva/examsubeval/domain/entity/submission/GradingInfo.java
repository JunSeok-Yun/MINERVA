package com.dumva.examsubeval.domain.entity.submission;

import com.dumva.examsubeval.domain.GradingStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// 채점 상태, 합격 여부, 제출 시간 등 공통 채점 정보
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Embeddable
public class GradingInfo {

    @Enumerated(EnumType.STRING)
    @Column(name = "grading_status", nullable = false, length = 20)
    private GradingStatus gradingStatus;

    @Column(name = "passed")
    private Boolean passed;

    @Column(name = "submitted_at", nullable = false)
    private LocalDateTime submittedAt;

    public GradingInfo(GradingStatus gradingStatus, Boolean passed, LocalDateTime submittedAt) {
        this.gradingStatus = gradingStatus;
        this.passed = passed;
        this.submittedAt = submittedAt;
    }

    public static GradingInfo init(LocalDateTime submittedAt) {
        return new GradingInfo(GradingStatus.PENDING, false, submittedAt);
    }

    public void update(GradingStatus gradingStatus, Boolean passed) {
        this.gradingStatus = gradingStatus;
        this.passed = passed;
    }
}
