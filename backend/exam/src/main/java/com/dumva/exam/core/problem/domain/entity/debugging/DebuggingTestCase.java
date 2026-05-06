package com.dumva.exam.core.problem.domain.entity.debugging;

import com.dumva.common.entity.BaseTimeEntity;
import io.hypersistence.utils.hibernate.id.Tsid;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "debugging_test_cases", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"problem_id", "version", "test_case_number"})})
public class DebuggingTestCase extends BaseTimeEntity {

    @Id
    @Tsid
    private Long id;

    @Column(name = "problem_id", nullable = false)
    private Long problemId;

    @Column(name = "version", nullable = false)
    private Integer version;

    @Column(name = "test_case_number", nullable = false)
    private Integer testCaseNumber;

    @Column(name = "input_data", nullable = false, columnDefinition = "TEXT")
    private String inputData;

    @Column(name = "output_data", nullable = false, columnDefinition = "TEXT")
    private String outputData;

    @Column(name = "is_hidden", nullable = false)
    private Boolean isHidden;

    @Column(name = "timeout_ms", nullable = false)
    private Integer timeoutMs;

    @Column(name = "memory_limit_mb", nullable = false)
    private Integer memoryLimitMb;
}
