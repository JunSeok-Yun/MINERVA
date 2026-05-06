package com.dumva.problem.core.problem.domain.entity.debugging;

import com.dumva.problem.core.problem.domain.entity.TestCaseBase;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Entity
@SuperBuilder
@Getter
@NoArgsConstructor
@AllArgsConstructor
/**
 * TODO: unique 제약조건 성능 이슈 + 제약조건 고려
 */
@Table(name = "debugging_test_cases", uniqueConstraints = {
        @UniqueConstraint(name = "uk_debugging_test_case",
                columnNames = {"problem_id", "version", "test_case_number"})
})
public class DebuggingTestCase extends TestCaseBase {

    @Column(name = "test_case_number", nullable = false)
    private Integer testCaseNumber;

    @Column(name = "input_data", nullable = false, columnDefinition = "TEXT")
    private String inputData;

    @Column(name = "output_data", columnDefinition = "TEXT")
    private String outputData;

    public static DebuggingTestCase from(
            Long problemId,
            Integer version,
            Integer testCaseNumber,
            Boolean isHidden,
            Integer timeoutMs,
            Integer memoryLimitMb,
            String inputData,
            String outputData
    ) {
        return DebuggingTestCase.builder()
                .problemId(problemId)
                .version(version)
                .testCaseNumber(testCaseNumber)
                .isHidden(isHidden != null ? isHidden : false)
                .timeoutMs(timeoutMs)
                .memoryLimitMb(memoryLimitMb)
                .inputData(inputData)
                .outputData(outputData)
                .build();
    }
}
