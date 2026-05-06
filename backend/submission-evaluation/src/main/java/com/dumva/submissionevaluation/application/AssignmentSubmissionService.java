package com.dumva.submissionevaluation.application;

import com.dumva.common.exception.DumvaException;
import com.dumva.submissionevaluation.application.dto.assignment.AssignmentDetailResult;
import com.dumva.submissionevaluation.application.dto.assignment.AssignmentSubmissionResult;
import com.dumva.submissionevaluation.domain.entity.AssignmentResult;
import com.dumva.submissionevaluation.domain.entity.Submission;
import com.dumva.submissionevaluation.domain.entity.mongo.SubmissionData;
import com.dumva.submissionevaluation.domain.repository.AssignmentResultRepository;
import com.dumva.submissionevaluation.domain.repository.SubmissionRepository;
import com.dumva.submissionevaluation.domain.repository.mongo.SubmissionDataRepository;
import com.dumva.submissionevaluation.global.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssignmentSubmissionService {
    private final AssignmentResultRepository assignmentResultRepository;
    private final SubmissionDataRepository submissionDataRepository;
    private final SubmissionRepository submissionRepository;

    public List<AssignmentSubmissionResult> getMyAssignmentSubmission(Long userId, Long problemId) {
        List<AssignmentResult> results =
                assignmentResultRepository.findAllWithSubmissionByProblemAndUser(userId, problemId);

        List<AssignmentSubmissionResult> response = new ArrayList<>();

        // TODO: 한번에 가져오도록 개선 필요
        for (AssignmentResult ar : results) {
            Submission submission = ar.getSubmission();
            SubmissionData data =
                    submissionDataRepository.getSubmissionDataById(submission.getSubmissionDataId());
            response.add(new AssignmentSubmissionResult(
                    submission.getId(),
                    submission.getSubmissionNo(),
                    submission.getUserNickname(),
                    ar.getTestPassedCount(),
                    ar.getTestTotalCount(),
                    ar.getTestPassedCount() == ar.getTestTotalCount(),
                    data.getLanguage(),
                    submission.getCreatedAt()
            ));
        }
        return response;
    }


    public List<AssignmentSubmissionResult> getOthersAssignmentSubmission(Long problemId, String userNickname) {
        String pattern = (userNickname == null || userNickname.isBlank()) ? null : userNickname + "%";

        List<AssignmentResult> results =
                assignmentResultRepository.findPassedByProblemAndUser(problemId, pattern);

        List<AssignmentSubmissionResult> resultList = new ArrayList<>();
        for (AssignmentResult ar : results) {
            Submission s = ar.getSubmission();
            SubmissionData data =
                    submissionDataRepository.getSubmissionDataById(s.getSubmissionDataId());
            AssignmentSubmissionResult dto = new AssignmentSubmissionResult(
                    s.getId(),
                    s.getSubmissionNo(),
                    s.getUserNickname(),
                    ar.getTestPassedCount(),
                    ar.getTestTotalCount(),
                    ar.getTestPassedCount() == ar.getTestTotalCount(),
                    data.getLanguage(),
                    s.getCreatedAt()
            );
            resultList.add(dto);
        }
        return resultList;
    }

    public AssignmentDetailResult getDetail(Long submissionId, Long userId) {
        AssignmentResult assignmentResult = assignmentResultRepository.findBySubmission_Id(submissionId)
                .orElseThrow(() -> new DumvaException(ErrorCode.SUBMISSION_NOT_FOUND));
        Long problemId = assignmentResult.getSubmission().getProblemId();
        int exist = assignmentResultRepository.countByProblemIdAndUserId(problemId, userId);
        if (exist == 0) {
            throw new DumvaException(ErrorCode.UNRESOLVED_PROBLEM);
        }
        String mongoId = submissionRepository.findSubmissionDataIdBySubmissionId(submissionId);
        SubmissionData submissionData = submissionDataRepository.getSubmissionDataById(mongoId);
        return AssignmentDetailResult.from(assignmentResult, submissionData);
    }
}
