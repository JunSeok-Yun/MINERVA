package com.dumva.exam.core.problem.application;

import com.dumva.exam.core.problem.application.dto.assignment.AssignmentSolutionResponse;
import com.dumva.exam.core.problem.application.dto.assignment.FileEntry;
import com.dumva.exam.core.problem.application.dto.debugging.DebuggingSolutionResponse;
import com.dumva.exam.core.problem.application.dto.debugging.ExecutionData;
import com.dumva.exam.core.problem.domain.entity.Problem;
import com.dumva.exam.core.problem.domain.entity.assignment.AssignmentProblemCode;
import com.dumva.exam.core.problem.domain.entity.debugging.DebuggingProblemCode;
import com.dumva.exam.core.problem.domain.entity.debugging.DebuggingTestCase;
import com.dumva.exam.core.problem.domain.repository.ProblemRepository;
import com.dumva.exam.core.problem.domain.repository.assignment.AssignmentProblemCodeRepository;
import com.dumva.exam.core.problem.domain.repository.debugging.DebuggingProblemCodeRepository;
import com.dumva.exam.core.problem.domain.repository.debugging.DebuggingTestCaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProblemSolutionService {

    private final ProblemRepository problemRepository;
    private final DebuggingTestCaseRepository debuggingTestCaseRepository;
    private final DebuggingProblemCodeRepository debuggingProblemCodeRepository;
    private final AssignmentProblemCodeRepository assignmentProblemCodeRepository;

    /**
     * 디버깅 문제 정답 조회
     */
    public DebuggingSolutionResponse getDebuggingSolution(Long problemId) {
        // 1. 최신 버전의 Problem 조회
        Problem problem = problemRepository.findByProblemIdAndIsCurrentVersion(problemId, true)
                        .orElseThrow(() -> new IllegalArgumentException("Problem not found: " + problemId));

        // 2. 테스트 케이스 조회 (모든 케이스 포함, hidden 포함)
        List<DebuggingTestCase> testCases = debuggingTestCaseRepository
                .findByProblemIdAndVersionOrderByTestCaseNumber(problemId, problem.getVersion());

        if (testCases.isEmpty()) {
            throw new IllegalArgumentException("No test cases found for problem: " + problemId);
        }

        // 3. 첫 번째 테스트 케이스에서 timeout, memory limit 가져오기
        DebuggingTestCase firstTestCase = testCases.getFirst();
        int timeoutMs = firstTestCase.getTimeoutMs();
        int memoryLimitMb = firstTestCase.getMemoryLimitMb();

        // 4. Language 조회 (DebuggingProblemCode에서)
        List<DebuggingProblemCode> problemCodes = debuggingProblemCodeRepository
                .findByProblemIdAndVersion(problemId, problem.getVersion());

        String language = problemCodes.isEmpty() ? null : problemCodes.getFirst().getLanguage();

        // 5. ExecutionData 리스트 생성
        List<ExecutionData> executionDataList = testCases.stream()
                .map(tc -> new ExecutionData(
                        tc.getInputData(),
                        tc.getOutputData(),
                        tc.getIsHidden()
                ))
                .collect(Collectors.toList());

        // 6. Response 생성
        return DebuggingSolutionResponse.of(
                problemId,
                language,
                timeoutMs,
                memoryLimitMb,
                executionDataList
        );
    }

    /**
     * 과제 문제 정답 조회
     */
    public AssignmentSolutionResponse getAssignmentSolution(Long problemId) {
        // 1. 최신 버전의 Problem 조회
        Problem problem = problemRepository.findByProblemIdAndIsCurrentVersion(problemId, true)
                        .orElseThrow(() -> new IllegalArgumentException("Problem not found: " + problemId));

        // 2. 과제 문제 코드 파일들 조회
        List<AssignmentProblemCode> problemCodes = assignmentProblemCodeRepository
                .findByProblemIdAndVersion(problemId, problem.getVersion());

        if (problemCodes.isEmpty()) {
            throw new IllegalArgumentException("No solution files found for problem: " + problemId);
        }

        // 3. Language 조회 (첫 번째 파일에서)
        String language = problemCodes.getFirst().getLanguage();

        // 4. FileEntry 리스트 생성
        List<FileEntry> files = problemCodes.stream()
                .map(code -> new FileEntry(
                        code.getFilePath(),
                        code.getContent()
                ))
                .collect(Collectors.toList());

        // 5. Response 생성
        return AssignmentSolutionResponse.of(
                problemId,
                language,
                files
        );
    }

}
