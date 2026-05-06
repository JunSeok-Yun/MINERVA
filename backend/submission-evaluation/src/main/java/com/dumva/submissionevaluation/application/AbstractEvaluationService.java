package com.dumva.submissionevaluation.application;

import com.dumva.submissionevaluation.application.dto.EvaluationResult;
import com.dumva.submissionevaluation.domain.entity.mongo.SubmissionData;
import com.dumva.submissionevaluation.infrastructure.redis.SubmissionNumberGenerator;
import lombok.RequiredArgsConstructor;

import java.util.concurrent.CompletableFuture;

@RequiredArgsConstructor
abstract class AbstractEvaluationService<T extends EvaluationResult, R> {
    protected final SubmissionNumberGenerator submissionNumberGenerator;
    protected final SubmissionService submissionService;

    /**
     * 전체 평가 프로세스
     * 1. SubmissionData 생성 및 저장
     * 2. 비동기 평가 수행
     * 3. 평가 완료 후 결과 저장
     */
    public CompletableFuture<T> evaluate(
            Long problemId,
            Long userId,
            String userNickname,
            R request
    ) {
        Long submissionNo = submissionNumberGenerator.generate();
        SubmissionData submissionData = createSubmissionData(problemId, userId, request);
        submissionService.saveSubmissionData(submissionData);

        CompletableFuture<T> evaluationFuture = doEvaluate(submissionNo, problemId, request);

        evaluationFuture.thenAccept(evaluationResult ->
                saveEvaluationResult(submissionNo, submissionData.getId(), problemId, userId, userNickname, evaluationResult)
        );

        return evaluationFuture;
    }

    protected abstract CompletableFuture<T> doEvaluate(Long submissionId, Long problemId, R request);

    protected abstract SubmissionData createSubmissionData(Long problemId, Long userId, R request);

    protected abstract void saveEvaluationResult(Long submissionId, String submissionDataId, Long problemId, Long userId, String userNickname, T evaluationResult);
}
