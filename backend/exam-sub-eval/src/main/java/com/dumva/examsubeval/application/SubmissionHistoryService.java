package com.dumva.examsubeval.application;

import com.dumva.common.exception.DumvaException;
import com.dumva.examsubeval.domain.ProblemType;
import com.dumva.examsubeval.domain.entity.mongo.CandidateSubmissionData;
import com.dumva.examsubeval.domain.repository.CandidateSubmissionDataRepository;
import com.dumva.examsubeval.global.ErrorCode;
import com.dumva.examsubeval.presentation.dto.history.AssignmentDetailResponse;
import com.dumva.examsubeval.presentation.dto.history.CodeReviewDetailResponse;
import com.dumva.examsubeval.presentation.dto.history.DebugDetailResponse;
import com.dumva.examsubeval.presentation.dto.history.IntentDetailResponse;
import com.dumva.examsubeval.presentation.dto.history.LastSubmissionStatusResponse;
import com.dumva.examsubeval.presentation.dto.history.SubmissionHistoryResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SubmissionHistoryService {

    private final CandidateSubmissionDataRepository candidateSubmissionDataRepository;

    /**
     * 특정 문제에 대한 모든 제출 내역 조회
     */
    public SubmissionHistoryResponse getSubmissionHistories(Long examId, Long candidateId, Long problemNo) {
        List<CandidateSubmissionData> submissions = candidateSubmissionDataRepository
                .findAllByExamIdAndCandidateIdAndProblemId(examId, candidateId, problemNo);
        return SubmissionHistoryResponse.from(submissions);
    }

    /**
     * 코드 리뷰 제출 내역 상세 조회
     */
    public CodeReviewDetailResponse getCodeReviewSubmissionDetail(String submissionId, Long candidateId) {
        CandidateSubmissionData submission = getSubmissionData(submissionId, candidateId, ProblemType.CODE_REVIEW);
        return CodeReviewDetailResponse.from(submission);
    }

    /**
     * 의도 추론 제출 내역 상세 조회
     */
    public IntentDetailResponse getIntentSubmissionDetail(String submissionId, Long candidateId) {
        CandidateSubmissionData submission = getSubmissionData(submissionId, candidateId, ProblemType.INTENT);
        return IntentDetailResponse.from(submission);
    }

    /**
     * 과제 제출 내역 상세 조회
     */
    public AssignmentDetailResponse getAssignmentSubmissionDetail(String submissionId, Long candidateId) {
        CandidateSubmissionData submission = getSubmissionData(submissionId, candidateId, ProblemType.ASSIGNMENT);
        return AssignmentDetailResponse.from(submission);
    }

    /**
     * 디버깅 제출 내역 상세 조회
     */
    public DebugDetailResponse getDebugSubmissionDetail(String submissionId, Long candidateId) {
        CandidateSubmissionData submission = getSubmissionData(submissionId, candidateId, ProblemType.DEBUG);
        return DebugDetailResponse.from(submission);
    }

    /**
     * 특정 문제의 최근 제출 상태 조회
     */
    public LastSubmissionStatusResponse getLastSubmissionStatus(Long examId, Long candidateId, Long problemId) {
        // MongoDB에서 가장 최근 제출 조회
        return candidateSubmissionDataRepository
                .findFirstByExamIdAndCandidateIdAndProblemIdOrderBySubmissionNumberDesc(examId, candidateId, problemId)
                .map(LastSubmissionStatusResponse::from)
                .orElseGet(() -> LastSubmissionStatusResponse.notSubmitted(problemId, null));
    }

    private CandidateSubmissionData getSubmissionData(String submissionId, Long candidateId, ProblemType expectedType) {
        CandidateSubmissionData submission = candidateSubmissionDataRepository.findById(submissionId)
                .orElseThrow(() -> new DumvaException(ErrorCode.SUBMISSION_NOT_FOUND));

        // 본인의 제출물인지 확인
        if (!submission.getCandidateId().equals(candidateId)) {
            throw new DumvaException(ErrorCode.SUBMISSION_ACCESS_DENIED);
        }

        // 문제 유형 확인
        if (submission.getProblemType() != expectedType) {
            throw new DumvaException(ErrorCode.PROBLEM_TYPE_MISMATCH);
        }

        return submission;
    }
}
