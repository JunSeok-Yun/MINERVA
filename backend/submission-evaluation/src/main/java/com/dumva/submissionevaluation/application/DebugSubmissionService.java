package com.dumva.submissionevaluation.application;

import com.dumva.common.exception.DumvaException;
import com.dumva.submissionevaluation.application.dto.debug.DebugDetailResult;
import com.dumva.submissionevaluation.application.dto.debug.DebugSubmissionResult;
import com.dumva.submissionevaluation.domain.entity.DebugResult;
import com.dumva.submissionevaluation.domain.entity.Submission;
import com.dumva.submissionevaluation.domain.entity.mongo.SubmissionData;
import com.dumva.submissionevaluation.domain.repository.DebugResultRepository;
import com.dumva.submissionevaluation.domain.repository.SubmissionRepository;
import com.dumva.submissionevaluation.domain.repository.mongo.SubmissionDataRepository;
import com.dumva.submissionevaluation.global.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DebugSubmissionService {
    private final DebugResultRepository debugResultRepository;
    private final SubmissionDataRepository submissionDataRepository;
    private final SubmissionRepository submissionRepository;

    public List<DebugSubmissionResult> getMyDebugSubmissions(Long userId, Long problemId) {
        List<Submission> submissions = submissionRepository.findAllByProblemIdAndUserId(problemId, userId);

        if (submissions.isEmpty()) {
            return Collections.emptyList();
        }
        List<DebugSubmissionResult> results = new ArrayList<>();

        for (Submission submission : submissions) {
            // DebugResult 조회
            DebugResult debugResult = debugResultRepository.findBySubmission(submission)
                    .orElseThrow(() -> new DumvaException(ErrorCode.SUBMISSION_NOT_FOUND));

            results.add(DebugSubmissionResult.from(debugResult));
        }
        return results;
    }

    public List<DebugSubmissionResult> getOthersDebugSubmission(Long problemId, String userNickname) {
        String pattern = (userNickname == null || userNickname.isBlank()) ? null : userNickname + "%";

        List<DebugResult> results = debugResultRepository.findPassedByProblemAndUser(problemId, pattern);
        return results.stream().map(DebugSubmissionResult::from).toList();
    }

    public DebugDetailResult getDetail(Long submissionId, Long userId) {
        DebugResult debugResult = debugResultRepository.findBySubmission_Id(submissionId)
                .orElseThrow(() -> new DumvaException(ErrorCode.SUBMISSION_NOT_FOUND));
        Long problemId = debugResult.getSubmission().getProblemId();
        int exist = debugResultRepository.countByProblemIdAndUserId(problemId, userId);
        if (exist == 0) {
            throw new DumvaException(ErrorCode.UNRESOLVED_PROBLEM);
        }
        String mongoId = submissionRepository.findSubmissionDataIdBySubmissionId(submissionId);
        SubmissionData submissionData = submissionDataRepository.getSubmissionDataById(mongoId);
        return DebugDetailResult.from(debugResult, submissionData);
    }
}
