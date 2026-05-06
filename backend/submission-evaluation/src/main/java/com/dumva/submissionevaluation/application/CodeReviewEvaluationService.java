package com.dumva.submissionevaluation.application;

import com.dumva.common.exception.DumvaException;
import com.dumva.submissionevaluation.application.dto.KeysetCursor;
import com.dumva.submissionevaluation.application.dto.codereview.*;
import com.dumva.submissionevaluation.application.dto.codereview.CodeReviewSolutionCommand.CodeReviewSolution;
import com.dumva.submissionevaluation.domain.TestType;
import com.dumva.submissionevaluation.domain.entity.CodeReviewResult;
import com.dumva.submissionevaluation.domain.entity.Submission;
import com.dumva.submissionevaluation.domain.entity.mongo.CodeReviewComment;
import com.dumva.submissionevaluation.domain.entity.mongo.SubmissionData;
import com.dumva.submissionevaluation.domain.repository.CodeReviewResultRepository;
import com.dumva.submissionevaluation.domain.repository.SubmissionRepository;
import com.dumva.submissionevaluation.domain.repository.mongo.SubmissionDataRepository;
import com.dumva.submissionevaluation.global.ErrorCode;
import com.dumva.submissionevaluation.infrastructure.gms.CodeReviewEvaluator;
import com.dumva.submissionevaluation.infrastructure.problem.ProblemClient;
import com.dumva.submissionevaluation.infrastructure.redis.SubmissionNumberGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
public class CodeReviewEvaluationService extends AbstractEvaluationService<CodeReviewEvaluationResult, List<UserCodeReviewCommand>> {
    private final CodeReviewResultRepository codeReviewResultRepository;
    private final SubmissionDataRepository submissionDataRepository;
    private final SubmissionRepository submissionRepository;

    private final CodeReviewEvaluator codeReviewEvaluator;
    private final ProblemClient problemClient;
    private static final int PAGE_SIZE = 10;


    public CodeReviewEvaluationService(
            SubmissionNumberGenerator submissionNumberGenerator,
            SubmissionService submissionService,
            CodeReviewResultRepository codeReviewResultRepository,
            SubmissionDataRepository submissionDataRepository,
            SubmissionRepository submissionRepository,
            CodeReviewEvaluator codeReviewEvaluator,
            ProblemClient problemClient
    ) {
        super(submissionNumberGenerator, submissionService);
        this.codeReviewResultRepository = codeReviewResultRepository;
        this.submissionDataRepository = submissionDataRepository;
        this.submissionRepository = submissionRepository;
        this.codeReviewEvaluator = codeReviewEvaluator;
        this.problemClient = problemClient;
    }

    @Override
    protected SubmissionData createSubmissionData(Long problemId, Long userId, List<UserCodeReviewCommand> request) {
        List<CodeReviewComment> comments = request.stream()
                .map(UserCodeReviewCommand::toComment)
                .toList();

        return SubmissionData.builder()
                .problemId(problemId)
                .userId(userId)
                .testType(TestType.CODE_REVIEW)
                .codeReviewComments(comments)
                .build();
    }

    /**
     * 코드 리뷰 - 취약점 문제 채점 - 비동기
     *
     * @param submissionId 제출 ID
     * @param problemId    문제 번호
     * @param request      사용자 입력 Command (평가용)
     * @return CodeReviewEvaluationResult LLM이 평가한 각 항목에 대한 코멘트, pass 여부, 맞은 개수 정보
     */
    @Override
    protected CompletableFuture<CodeReviewEvaluationResult> doEvaluate(Long submissionId, Long problemId, List<UserCodeReviewCommand> request) {
        CodeReviewSolutionCommand codeReviewSolutionCommand = problemClient.getCodeReviewSolution(problemId);
        int passThreshold = codeReviewSolutionCommand.passThreshold();
        List<CodeReviewSolution> codeReviewSolutions = codeReviewSolutionCommand.codeReviewSolutions();

        return codeReviewEvaluator.evaluate(codeReviewSolutions, request)
                .thenApply(results -> createResult(results, codeReviewSolutions, passThreshold))
                .exceptionally(ex -> {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;

                    if (cause instanceof DumvaException) {
                        throw (DumvaException) cause;
                    }

                    if (cause instanceof InterruptedException) {
                        Thread.currentThread().interrupt();
                    }

                    log.error("[CodeReviewEvaluation] LLM call failed", ex);
                    throw new DumvaException(ErrorCode.GMS_SERVICE_UNAVAILABLE);
                });
    }

    @Override
    @Transactional
    protected void saveEvaluationResult(
            Long submissionId,
            String submissionDataId,
            Long problemId,
            Long userId,
            String userNickname,
            CodeReviewEvaluationResult evaluationResult
    ) {
        Submission savedSubmission = submissionService.saveSubmission(
                submissionId,
                submissionDataId,
                problemId,
                userId,
                userNickname,
                TestType.CODE_REVIEW,
                evaluationResult.passed()
                        ? Submission.EvaluationResult.PASS
                        : Submission.EvaluationResult.FAIL
        );

        CodeReviewResult codeReviewResult = CodeReviewResult.of(
                savedSubmission,
                evaluationResult.coreCount(),
                evaluationResult.coreCorrectCount(),
                evaluationResult.totalCount(),
                evaluationResult.totalCorrectCount(),
                evaluationResult.passThreshold()
        );

        codeReviewResultRepository.save(codeReviewResult);
    }

    private CodeReviewEvaluationResult createResult(
            List<CodeReviewItemResult> results,
            List<CodeReviewSolution> codeReviewSolutions,
            int passThreshold
    ) {
        int coreCount = (int) codeReviewSolutions.stream().filter(CodeReviewSolution::isCore).count();
        int coreCorrectCount = (int) results.stream().filter(r -> r.isCorrect() && r.isCore()).count();
        int totalCorrectCount = (int) results.stream().filter(CodeReviewItemResult::isCorrect).count();

        boolean passed = calculatePassed(coreCount, coreCorrectCount, totalCorrectCount, passThreshold);

        return CodeReviewEvaluationResult.of(
                results,
                passed,
                coreCount,
                coreCorrectCount,
                codeReviewSolutions.size(),
                totalCorrectCount,
                passThreshold
        );
    }

    /**
     * 통과 여부 계산 함수
     * 조건:
     * 1. core 문제 전부 정답
     * 2. 전체 정답 개수 >= passThreshold
     */
    private boolean calculatePassed(
            int coreCount,
            int coreCorrectCount,
            int totalCorrectCount,
            int passThreshold
    ) {
        boolean corePassed = coreCount == coreCorrectCount;
        boolean totalPassed = totalCorrectCount >= passThreshold;

        return corePassed && totalPassed;
    }

    // 특정 문제에 대한 PASS된 코드 리뷰 제출 내역 조회
    public List<CodeReviewSubResult> getCodeReviewSubmissions(Long problemId, String userNickname, KeysetCursor cursor) {
        List<CodeReviewSubResult> results = codeReviewResultRepository.findDtoByProblemWithKeyset(
                problemId,
                null,
                userNickname,
                true,
                cursor.submissionId(),
                PageRequest.of(0, PAGE_SIZE)
        );

        if (results.isEmpty()) {
            return Collections.emptyList();
        }
        return results;
    }

    // 본인의 특정 문제에 대한 모든 코드 리뷰 제출 내역 조회 (PASS/FAIL 모두)
    public List<CodeReviewSubResult> getMyCodeReviewSubmissions(Long problemId, Long userId, KeysetCursor cursor) {
        List<CodeReviewSubResult> results = codeReviewResultRepository.findDtoByProblemWithKeyset(
                problemId,
                userId,
                null,
                false,
                cursor.submissionId(),
                PageRequest.of(0, PAGE_SIZE)
        );

        if (results.isEmpty()) {
            return Collections.emptyList();
        }
        return results;
    }

    public CodeReviewDetailResult getCodeReviewDetail(Long submissionId, Long userId) {
        CodeReviewResult result = codeReviewResultRepository.findBySubmission_Id(submissionId);
        Long problemId = result.getSubmission().getProblemId();
        int exist = codeReviewResultRepository.countByProblemIdAndUserId(problemId, userId);
        if (exist == 0) {
            throw new DumvaException(ErrorCode.UNRESOLVED_PROBLEM);
        }
        String mongoId = submissionRepository.findSubmissionDataIdBySubmissionId(submissionId);
        SubmissionData submissionData = submissionDataRepository.getSubmissionDataById(mongoId);
        return CodeReviewDetailResult.of(submissionData.getCodeReviewComments(), submissionData.getCreatedAt());
    }
}
