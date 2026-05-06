package com.dumva.submissionevaluation.domain.entity;

import com.dumva.common.entity.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

// TODO: 개별 테스트 케이스에 대해 시간, 메모리를 제한할지 / 전체 합계에 대해 제한할지 논의 필요
@Getter
@NoArgsConstructor
@Entity
@Table(name = "debug_results")
public class DebugResult extends BaseTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submission_id", nullable = false, unique = true)
    private Submission submission;

    private Integer testTotalCount;
    private Integer testPassedCount;

    private Integer executionTimeMs;
    private Integer timeLimitMs;

    private Integer memoryUsedMb;
    private Integer memoryLimitMb;

    public static DebugResult create(Submission submission) {
        DebugResult result = new DebugResult();
        result.submission = submission;
        return result;
    }

    public void recordTestResult(Integer totalCount, Integer passedCount) {
        this.testTotalCount = totalCount;
        this.testPassedCount = passedCount;
    }

    public void recordExecution(Integer executionTimeMs, Integer timeLimitMs) {
        this.executionTimeMs = executionTimeMs;
        this.timeLimitMs = timeLimitMs;
    }

    public void recordMemoryUsage(Integer usedMb, Integer limitMb) {
        this.memoryUsedMb = usedMb;
        this.memoryLimitMb = limitMb;
    }
}