package com.dumva.submissionevaluation.application;

import com.dumva.submissionevaluation.application.dto.assignment.AssignmentEvaluationCommand;
import com.dumva.submissionevaluation.application.dto.assignment.AssignmentEvaluationResult;
import com.dumva.submissionevaluation.application.dto.assignment.AssignmentSolutionCommand;
import com.dumva.submissionevaluation.application.dto.assignment.UserAssignmentCommand;
import com.dumva.submissionevaluation.application.util.TestCaseParser;
import com.dumva.submissionevaluation.domain.TestType;
import com.dumva.submissionevaluation.domain.entity.AssignmentResult;
import com.dumva.submissionevaluation.domain.entity.Submission;
import com.dumva.submissionevaluation.domain.entity.mongo.SubmissionData;
import com.dumva.submissionevaluation.domain.repository.AssignmentResultRepository;
import com.dumva.submissionevaluation.infrastructure.executor.BaseExecutor;
import com.dumva.submissionevaluation.infrastructure.executor.ExecutorFactory;
import com.dumva.submissionevaluation.infrastructure.executor.dto.CodeExecutorResponse;
import com.dumva.submissionevaluation.infrastructure.problem.ProblemClient;
import com.dumva.submissionevaluation.infrastructure.redis.SubmissionNumberGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@Service
public class AssignmentEvaluationService extends AbstractEvaluationService<AssignmentEvaluationResult, UserAssignmentCommand> {
    private final AssignmentResultRepository assignmentResultRepository;
    private final ExecutorFactory executorFactory;
    private final ProblemClient problemClient;

    public AssignmentEvaluationService(
            SubmissionNumberGenerator submissionNumberGenerator,
            SubmissionService submissionService,
            AssignmentResultRepository assignmentResultRepository,
            ProblemClient problemClient,
            ExecutorFactory executorFactory
    ) {
        super(submissionNumberGenerator, submissionService);
        this.assignmentResultRepository = assignmentResultRepository;
        this.problemClient = problemClient;
        this.executorFactory = executorFactory;
    }


    @Override
    protected CompletableFuture<AssignmentEvaluationResult> doEvaluate(Long submissionId, Long problemId, UserAssignmentCommand request) {
        // 1. 모범 답안 가져오기
        AssignmentSolutionCommand assignmentSolutionCommand = AssignmentSolutionCommand.from(problemClient.getAssignmentSolution(problemId));
        log.info("[디버깅 솔루션] {}", assignmentSolutionCommand);

        // 2. evaluator 호출하기
        AssignmentEvaluationCommand evaluationCommand = AssignmentEvaluationCommand.from(request, assignmentSolutionCommand);
        BaseExecutor<AssignmentEvaluationCommand> executor = executorFactory.getExecutor("spring", AssignmentEvaluationCommand.class);
        ExecutorService exec = Executors.newCachedThreadPool();
        return CompletableFuture.supplyAsync(() -> {
            CodeExecutorResponse executeLog = executor.execute(evaluationCommand);
            log.info("[채점 로그]: {}", executeLog);

            AssignmentEvaluationResult evaluationResult = TestCaseParser.parseTestCaseSet(executeLog.stdout());
            log.info("[채점 결과]: {}", evaluationResult);

            return evaluationResult;
        }, exec);
    }

    @Override
    @Transactional
    protected void saveEvaluationResult(
            Long submissionId,
            String submissionData,
            Long problemId,
            Long userId,
            String userNickname,
            AssignmentEvaluationResult evaluationResult
    ) {
        Submission savedSubmission = submissionService.saveSubmission(
                submissionId,
                submissionData,
                problemId,
                userId,
                userNickname,
                TestType.ASSIGNMENT,
                evaluationResult.passed()
                        ? Submission.EvaluationResult.PASS
                        : Submission.EvaluationResult.FAIL
        );

        AssignmentResult assignmentResult = AssignmentResult.of(
                savedSubmission,
                evaluationResult.testTotalCount(),
                evaluationResult.testPassedCount()
        );
        assignmentResultRepository.save(assignmentResult);
    }

    @Override
    protected SubmissionData createSubmissionData(Long problemId, Long userId, UserAssignmentCommand request) {
        return SubmissionData.builder()
                .problemId(problemId)
                .userId(userId)
                .testType(TestType.ASSIGNMENT)
                .files(request.toFileEntity())
                .language(request.language())
                .build();
    }
}
