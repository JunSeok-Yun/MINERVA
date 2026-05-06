package com.dumva.submissionevaluation.application;

import com.dumva.submissionevaluation.application.dto.submission.SubmissionResult;
import com.dumva.submissionevaluation.domain.TestType;
import com.dumva.submissionevaluation.domain.entity.Submission;
import com.dumva.submissionevaluation.domain.entity.mongo.SubmissionData;
import com.dumva.submissionevaluation.domain.repository.SubmissionRepository;
import com.dumva.submissionevaluation.domain.repository.mongo.SubmissionDataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubmissionService {
    private final SubmissionRepository submissionRepository;
    private final SubmissionDataRepository submissionDataRepository;

    /**
     * SubmissionData 저장 (MongoDB)
     */
    public void saveSubmissionData(SubmissionData submissionData) {
        submissionDataRepository.save(submissionData);
    }

    /**
     * Submission 엔티티 저장 (PostgreSQL)
     */
    @Transactional
    public Submission saveSubmission(Long submissionNo, String submissionDataId, Long problemId, Long userId, String userNickname, TestType testType, Submission.EvaluationResult evaluationResult) {
        Submission submission = Submission.of(submissionNo, submissionDataId, problemId, userId, userNickname, testType, evaluationResult);
        return submissionRepository.save(submission);
    }

    /**
     * 특정 문제의 특정 사용자 제출 결과 이력 조회
     */
    public SubmissionResult getUserSubmissionsForProblem(Long problemId, Long userId) {
        List<Submission> submissions = submissionRepository.findByProblemIdAndUserIdOrderByCreatedAtDesc(problemId, userId);
        return SubmissionResult.of(submissions);
    }

    /**
     * 특정 문제의 모든 제출 결과 이력 조회
     */
    public SubmissionResult getAllSubmissionsForProblem(Long problemId) {
        List<Submission> submissions = submissionRepository.findByProblemId(problemId);
        return SubmissionResult.of(submissions);
    }

    public SubmissionResult getPassedSubmissions(Long problemId, String userNickname) {
        String pattern = (userNickname == null || userNickname.isBlank()) ? null : userNickname + "%";
        List<Submission> submissions = submissionRepository.findPassedSubmissions(problemId, Submission.EvaluationResult.PASS, pattern);
        return SubmissionResult.of(submissions);
    }

    /**
     * 특정 사용자가 PASS한 모든 문제 조회
     */
    public SubmissionResult getMyAllPassedSubmissions(Long userId) {
        List<Submission> submissions = submissionRepository.findByUserIdAndEvaluationResultOrderByCreatedAtDesc(userId, Submission.EvaluationResult.PASS);
        return SubmissionResult.of(submissions);
    }
}