package com.dumva.examsubeval.application;

import com.dumva.examsubeval.application.dto.assignment.AssignmentEvaluationResult;
import com.dumva.examsubeval.application.dto.assignment.AssignmentExecutionBundle;
import com.dumva.examsubeval.application.dto.assignment.AssignmentSolutionCommand;
import com.dumva.examsubeval.application.dto.submission.SubmitAssignmentCommand;
import com.dumva.examsubeval.application.util.TestCaseParser;
import com.dumva.examsubeval.domain.entity.mongo.CandidateSubmissionData;
import com.dumva.examsubeval.domain.repository.CandidateSubmissionDataRepository;
import com.dumva.examsubeval.infrastructure.examploblem.ProblemClient;
import com.dumva.examsubeval.infrastructure.executor.BaseExecutor;
import com.dumva.examsubeval.infrastructure.executor.ExecutorFactory;
import com.dumva.examsubeval.infrastructure.executor.response.CodeExecutorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssignmentService {
    private final CandidateSubmissionDataRepository candidateSubmissionDataRepository;
    private final ProblemClient problemClient;
    private final ExecutorFactory executorFactory;

    /**
     * 과제 문제 제출
     */
    @Transactional
    public CompletableFuture<AssignmentEvaluationResult> submitAssignment(SubmitAssignmentCommand command) {
        log.info("Submitting assignment - examId: {}, candidateId: {}, problemId: {}",
                command.getExamId(), command.getCandidateId(), command.getProblemId());

        // 1. 제출 기록 생성
        CandidateSubmissionData submission = createSubmission(command);

        // 2. 문제 솔루션 가져오기
        AssignmentSolutionCommand solution = AssignmentSolutionCommand.from(problemClient.getAssignmentProblem(command.getProblemId()));
        log.info("[과제 솔루션] {}", solution);

        // 3. 실행기 선택 (하드코딩)
        BaseExecutor<AssignmentExecutionBundle> executor = executorFactory.getExecutor("spring", AssignmentExecutionBundle.class);
        log.info("[EXECUTOR 선택] {}", executor.getClass().getSimpleName());

        // 4. 테스트 실행
        ExecutorService exec = Executors.newCachedThreadPool();
        return CompletableFuture.supplyAsync(() -> {
            AssignmentExecutionBundle bundle = AssignmentExecutionBundle.from(command.getLanguage(), command.getFiles(), solution.files());
            CodeExecutorResponse executeLog = executor.execute(bundle);
            log.info("[채점 로그]: {}", executeLog);

            AssignmentEvaluationResult result = TestCaseParser.parseTestCaseSet(executeLog.stdout());
            log.info("[채점 결과]: {}", result);

            submission.updateGradingResult(result.toEntity());
            candidateSubmissionDataRepository.save(submission);
            return result;
        }, exec);
    }

    private CandidateSubmissionData createSubmission(SubmitAssignmentCommand command) {
        int submissionNumber = getNextSubmissionNumber(
                command.getExamId(),
                command.getCandidateId(),
                command.getProblemId()
        );

        CandidateSubmissionData submission = command.toEntity(submissionNumber);
        candidateSubmissionDataRepository.save(submission);

        log.info("Debug submitted - submissionId: {}, submissionNumber: {}",
                submission.getId(), submissionNumber);

        return submission;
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
