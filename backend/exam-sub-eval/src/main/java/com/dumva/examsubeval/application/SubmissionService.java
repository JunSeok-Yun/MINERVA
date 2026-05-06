package com.dumva.examsubeval.application;

import com.dumva.examsubeval.application.dto.submission.*;
import com.dumva.examsubeval.domain.entity.mongo.CandidateSubmissionData;
import com.dumva.examsubeval.domain.repository.CandidateSubmissionDataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SubmissionService {

    private final CandidateSubmissionDataRepository candidateSubmissionDataRepository;

    /**
     * 코드 리뷰 문제 제출
     */
    @Transactional
    public SubmissionResult submitCodeReview(SubmitCodeReviewCommand command) {
        log.info("Submitting code review - examId: {}, candidateId: {}, problemId: {}",
                command.getExamId(), command.getCandidateId(), command.getProblemId());

        // 제출 번호 계산 (기존 제출 개수 + 1)
        int submissionNumber = getNextSubmissionNumber(
                command.getExamId(),
                command.getCandidateId(),
                command.getProblemId()
        );

        // 제출물 생성 및 저장
        CandidateSubmissionData submission = CandidateSubmissionData.createCodeReview(
                command.getCandidateId(),
                command.getCandidateName(),
                command.getCandidateEmail(),
                command.getExamId(),
                command.getProblemId(),
                submissionNumber,
                command.getCodeReviewComments()
        );

        candidateSubmissionDataRepository.save(submission);

        log.info("Code review submitted - submissionId: {}, submissionNumber: {}",
                submission.getId(), submissionNumber);

        return SubmissionResult.of(submission.getId(), submissionNumber);
    }

    /**
     * 의도 파악 문제 제출
     */
    @Transactional
    public SubmissionResult submitIntent(SubmitIntentCommand command) {
        log.info("Submitting intent - examId: {}, candidateId: {}, problemId: {}, candidateName:{}",
                command.getExamId(), command.getCandidateId(), command.getProblemId(), command.getCandidateName());

        int submissionNumber = getNextSubmissionNumber(
                command.getExamId(),
                command.getCandidateId(),
                command.getProblemId()
        );

        CandidateSubmissionData submission = CandidateSubmissionData.createIntent(
                command.getCandidateId(),
                command.getCandidateName(),
                command.getCandidateEmail(),
                command.getExamId(),
                command.getProblemId(),
                submissionNumber,
                command.getIntentComments()
        );

        candidateSubmissionDataRepository.save(submission);

        log.info("Intent submitted - submissionId: {}, submissionNumber: {}",
                submission.getId(), submissionNumber);

        return SubmissionResult.of(submission.getId(), submissionNumber);
    }


    /**
     * 다음 제출 번호 계산
     * 해당 응시자의 해당 문제에 대한 기존 제출 개수 + 1
     */
    private int getNextSubmissionNumber(Long examId, Long candidateId, Long problemId) {
        return candidateSubmissionDataRepository
                .findFirstByExamIdAndCandidateIdAndProblemIdOrderBySubmissionNumberDesc(
                        examId, candidateId, problemId
                )
                .map(submission -> submission.getSubmissionNumber() + 1)
                .orElse(1);
    }
}