package com.dumva.submissionevaluation.application;

import com.dumva.common.exception.DumvaException;
import com.dumva.submissionevaluation.application.dto.KeysetCursor;
import com.dumva.submissionevaluation.application.dto.intent.*;
import com.dumva.submissionevaluation.application.dto.intent.IntentSolutionCommand.IntentSolution;
import com.dumva.submissionevaluation.domain.TestType;
import com.dumva.submissionevaluation.domain.entity.IntentResult;
import com.dumva.submissionevaluation.domain.entity.Submission;
import com.dumva.submissionevaluation.domain.entity.mongo.IntentComment;
import com.dumva.submissionevaluation.domain.entity.mongo.SubmissionData;
import com.dumva.submissionevaluation.domain.repository.IntentResultRepository;
import com.dumva.submissionevaluation.domain.repository.SubmissionRepository;
import com.dumva.submissionevaluation.domain.repository.mongo.SubmissionDataRepository;
import com.dumva.submissionevaluation.global.ErrorCode;
import com.dumva.submissionevaluation.infrastructure.gms.IntentEvaluator;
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
public class IntentEvaluationService extends AbstractEvaluationService<IntentEvaluationResult, List<UserIntentCommand>> {
    private final IntentResultRepository intentResultRepository;
    private final SubmissionDataRepository submissionDataRepository;
    private final SubmissionRepository submissionRepository;

    private final IntentEvaluator intentEvaluator;
    private final ProblemClient problemClient;

    private static final int PAGE_SIZE = 10;

    public IntentEvaluationService(
            SubmissionNumberGenerator submissionNumberGenerator,
            SubmissionService submissionService,
            IntentResultRepository intentResultRepository,
            SubmissionDataRepository submissionDataRepository,
            SubmissionRepository submissionRepository,
            IntentEvaluator intentEvaluator,
            ProblemClient problemClient
    ) {
        super(submissionNumberGenerator, submissionService);
        this.intentResultRepository = intentResultRepository;
        this.submissionDataRepository = submissionDataRepository;
        this.submissionRepository = submissionRepository;
        this.intentEvaluator = intentEvaluator;
        this.problemClient = problemClient;
    }

    @Override
    protected SubmissionData createSubmissionData(Long problemId, Long userId, List<UserIntentCommand> request) {
        List<IntentComment> comments = request.stream()
                .map(UserIntentCommand::toComment)
                .toList();

        return SubmissionData.builder()
                .problemId(problemId)
                .userId(userId)
                .testType(TestType.INTENT)
                .intentComments(comments)
                .build();
    }

    /**
     * 코드 리뷰 - 의도 파악 문제 채점 - 비동기
     *
     * @param submissionId 제출 ID
     * @param problemId    문제 번호
     * @param request      사용자 입력 Command (평가용)
     * @return IntentEvaluationResult LLM이 평가한 각 항목에 대한 코멘트, pass 여부, 맞은 개수 정보
     */
    @Override
    protected CompletableFuture<IntentEvaluationResult> doEvaluate(Long submissionId, Long problemId, List<UserIntentCommand> request) {
        IntentSolutionCommand intentSolutionCommand = problemClient.getIntentSolution(problemId);
        List<IntentSolution> intentSolutions = intentSolutionCommand.intentSolutions();

        return intentEvaluator.evaluate(intentSolutions, request)
                .thenApply(results -> createResult(results, intentSolutions.size()))
                .exceptionally(ex -> {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;

                    if (cause instanceof DumvaException) {
                        throw (DumvaException) cause;
                    }

                    if (cause instanceof InterruptedException) {
                        Thread.currentThread().interrupt();
                    }

                    log.error("[IntentEvaluation] LLM call failed", ex);
                    throw new DumvaException(ErrorCode.GMS_SERVICE_UNAVAILABLE);
                });
    }

    @Override
    @Transactional
    protected void saveEvaluationResult(
            Long submissionId,
            String submissionData,
            Long problemId,
            Long userId,
            String userNickname,
            IntentEvaluationResult evaluationResult
    ) {
        Submission savedSubmission = submissionService.saveSubmission(
                submissionId,
                submissionData,
                problemId,
                userId,
                userNickname,
                TestType.INTENT,
                evaluationResult.passed()
                        ? Submission.EvaluationResult.PASS
                        : Submission.EvaluationResult.FAIL
        );


        IntentResult intentResult = IntentResult.of(
                savedSubmission,
                evaluationResult.totalCount(),
                evaluationResult.totalCorrectCount()
        );

        intentResultRepository.save(intentResult);
    }

    /**
     * 개별 채점 결과를 집계하여 최종 평가 결과 생성
     */
    private IntentEvaluationResult createResult(
            List<IntentItemResult> results,
            int totalCount
    ) {
        int totalCorrectCount = (int) results.stream()
                .filter(IntentItemResult::isCorrect)
                .count();

        boolean passed = totalCorrectCount == totalCount;

        return IntentEvaluationResult.of(
                results,
                passed,
                totalCount,
                totalCorrectCount
        );
    }

    // 특정 문제에 대한 PASS된 의도 평가 제출 내역 조회
    public List<IntentSubResult> getIntentSubmissions(Long problemId, String userNickname, KeysetCursor cursor) {
        List<IntentSubResult> results = intentResultRepository.findDtoByProblemWithKeyset(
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

    // 본인의 특정 문제에 대한 모든 의도 평가 제출 내역 조회 (PASS/FAIL 모두)
    public List<IntentSubResult> getMyIntentSubmissions(Long problemId, Long userId, KeysetCursor cursor) {
        List<IntentSubResult> results = intentResultRepository.findDtoByProblemWithKeyset(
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

    public IntentDetailResult getIntentDetail(Long submissionId, Long userId) {
        IntentResult result = intentResultRepository.findBySubmission_Id(submissionId);
        Long problemId = result.getSubmission().getProblemId();
        int exist = intentResultRepository.countByProblemIdAndUserId(problemId, userId);
        if (exist == 0) {
            throw new DumvaException(ErrorCode.UNRESOLVED_PROBLEM);
        }
        String mongoId = submissionRepository.findSubmissionDataIdBySubmissionId(submissionId);
        SubmissionData submissionData = submissionDataRepository.getSubmissionDataById(mongoId);
        return IntentDetailResult.of(submissionData.getIntentComments(), submissionData.getCreatedAt());
    }
}
