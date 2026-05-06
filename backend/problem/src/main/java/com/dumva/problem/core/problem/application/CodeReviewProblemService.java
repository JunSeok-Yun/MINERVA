package com.dumva.problem.core.problem.application;

import com.dumva.problem.core.problem.application.dto.codereview.CodeReviewProblemCreateCommand;
import com.dumva.problem.core.problem.application.dto.codereview.CodeReviewProblemResult;
import com.dumva.problem.core.problem.application.dto.codereview.CodeReviewSolution;
import com.dumva.problem.core.problem.application.dto.codereview.CodeReviewSolutionResult;
import com.dumva.problem.core.problem.application.dto.query.ProblemOffsetPageRequest;
import com.dumva.problem.core.problem.application.dto.query.ProblemOffsetPageResponse;
import com.dumva.problem.core.problem.application.dto.query.ProblemSearchRequest;
import com.dumva.problem.core.problem.domain.entity.*;
import com.dumva.problem.core.problem.domain.entity.codereview.CodeReviewAnswer;
import com.dumva.problem.core.problem.domain.entity.codereview.CodeReviewProblem;
import com.dumva.problem.core.problem.domain.repository.ProblemRepository;
import com.dumva.problem.core.problem.domain.repository.codereview.CodeReviewAnswerRepository;
import com.dumva.problem.core.problem.domain.repository.codereview.CodeReviewProblemRepository;
import com.dumva.problem.core.problem.domain.repository.projection.ProblemListProjection;
import com.dumva.problem.core.problem.infrastructure.submission.SubmissionEvaluationClient;
import com.dumva.problem.core.problem.infrastructure.submission.dto.ProblemDetailStatistics;
import com.dumva.problem.core.problem.infrastructure.submission.dto.ProblemSummary;
import com.dumva.problem.core.problem.presentation.dto.ProblemListResponse;
import com.dumva.problem.global.constant.ProblemType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CodeReviewProblemService {

    private final ProblemCommonService problemCommonService;
    private final CodeReviewProblemRepository codeReviewProblemRepository;
    private final CodeReviewAnswerRepository codeReviewAnswerRepository;
    private final ProblemRepository problemRepository;
    private final SubmissionEvaluationClient submissionEvaluationClient;

    @Transactional(readOnly = true)
    public ProblemOffsetPageResponse getCodeReviewProblems(ProblemSearchRequest request) {

        ProblemOffsetPageRequest pageRequest = request.toOffsetRequest();
        int pageSize = pageRequest.pageSize();

        // Pageable 생성
        Pageable pageable = PageRequest.of(
                pageRequest.page(),
                pageSize * 3
        );

        // Page를 사용하여 한 번에 데이터와 totalCount 조회
        Page<ProblemListProjection> page =
                problemRepository.findCodeReviewProblemsByPage(
                        request.hasSearch() ? request.getSearch() : null,
                        pageable
                );

        List<ProblemListProjection> problems = page.getContent();
        long totalCount = page.getTotalElements();

        List<Long> allProblemIds = problems.stream()
                .map(ProblemListProjection::problemId)
                .toList();

        // 태그 정보 조회 및 매핑
        Map<Long, List<String>> tagsByProblemId = new HashMap<>();
        if (!allProblemIds.isEmpty()) {
            List<Object[]> tagResults =
                    problemRepository.findTagsByProblemIds(allProblemIds);
            for (Object[] row : tagResults) {
                Long problemId = (Long) row[0];
                String tagName = (String) row[1];
                tagsByProblemId
                        .computeIfAbsent(problemId, k -> new ArrayList<>())
                        .add(tagName);
            }
        }

        List<ProblemListProjection> problemsWithTags = problems.stream()
                .map(p -> new ProblemListProjection(
                        p.problemId(),
                        p.problemNo(),
                        p.problemType(),
                        p.title(),
                        p.description(),
                        tagsByProblemId.getOrDefault(p.problemId(),
                                Collections.emptyList()),
                        p.language(),
                        p.status(),
                        p.createdAt()
                ))
                .toList();

        // 태그 필터링
        List<ProblemListProjection> tagFiltered = problemsWithTags.stream()
                .filter(projection -> !request.hasTags() ||
                        problemCommonService.matchesTagFilter(projection,
                                request))
                .limit(pageSize)
                .toList();

        List<Long> filteredProblemIds = tagFiltered.stream()
                .map(ProblemListProjection::problemId)
                .toList();

        // 제출 정보 조회
        Long currentUserId = problemCommonService.resolveCurrentUserId();
        Map<Long, ProblemSummary> summaries = filteredProblemIds.isEmpty()
                ? Collections.emptyMap()
                :

                submissionEvaluationClient.fetchProblemSummaries(filteredProblemIds,
                        currentUserId);

        // 제출 상태 필터링
        List<ProblemListProjection> statusFiltered =
                request.hasSubmitStatusFilter()
                        ? tagFiltered.stream()
                        .filter(projection ->

                                problemCommonService.matchesSubmitStatusFilter(

                                        summaries.getOrDefault(projection.problemId(),


                                                ProblemSummary.empty(projection.problemId())),
                                        request.getFilterSubmitStatus()))
                        .toList()
                        : tagFiltered;

        // 최종 응답 생성
        List<ProblemListResponse> contents = statusFiltered.stream()
                .map(projection -> {
                    ProblemSummary summary = summaries.getOrDefault(
                            projection.problemId(),
                            ProblemSummary.empty(projection.problemId())
                    );

                    return ProblemListResponse.of(
                            projection.problemId(),
                            projection.problemNo(),
                            projection.title(),
                            ProblemType.CODE_REVIEW.name(),
                            projection.tags(),
                            projection.language(),
                            summary.totalSubmissions(),
                            summary.passedSubmissions(),
                            summary.passRate(),
                            summary.latestResult() != null ?
                                    summary.latestResult() : "NONE",
                            summary.latestSubmittedAt()
                    );
                })
                .toList();

        int totalPages = (int) Math.ceil((double) totalCount / pageSize);
        boolean hasNext = pageRequest.page() < totalPages - 1;
        boolean hasPrevious = pageRequest.page() > 0;

        return ProblemOffsetPageResponse.of(
                contents,
                pageRequest.page(),
                totalPages,
                totalCount,
                pageSize,
                hasNext,
                hasPrevious
        );

    }


    @Transactional(readOnly = true)
    public CodeReviewProblemResult getCodeReviewDetails(Long problemId) {

        ProblemBase problemBase = problemCommonService.findProblemBase(problemId);
        Problem problem = problemCommonService.findProblem(problemId, true);
        List<String> tags = problemCommonService.findProblemTags(problemId);

        CodeReviewProblem codeReviewProblem = codeReviewProblemRepository
                .findByProblemIdAndVersion(problemId, problem.getVersion())
                .orElseThrow(() -> new IllegalArgumentException("해당 번호의 문제에 대한 정보가 없습니다. problemId: " +  problemId));

        List<CodeReviewAnswer> answers = codeReviewAnswerRepository
                .findByProblemIdAndVersionOrderByAnswerNumberAsc(problemId, problem.getVersion());

        long coreCount = answers.stream()
                .filter(CodeReviewAnswer::getIsCore)
                .count();

        int totalCount = answers.size();
        int minorCount = totalCount - (int) coreCount;

        CodeReviewProblemResult.AnswerCount answerCount = CodeReviewProblemResult.AnswerCount.of(
                (int) coreCount,
                minorCount,
                totalCount,
                codeReviewProblem.getCorrectCount()
        );

        Long currentUserId = problemCommonService.resolveCurrentUserId();
        ProblemDetailStatistics statistics = submissionEvaluationClient
                .fetchProblemDetailStatistics(problemId, currentUserId);


        return CodeReviewProblemResult.of(
                problemBase.getProblemId(),
                problemBase.getProblemNo(),
                problem.getTitle(),
                problemBase.getProblemType().name(),
                codeReviewProblem.getLanguage(),
                problemBase.getAuthorUserName(),
                tags,
                problem.getCreatedAt(),
                problem.getDescription(),
                codeReviewProblem.getContent(),
                statistics.submitStatus(),
                statistics.submitCount(),
                statistics.solvedCount(),
                statistics.solvedRate(),
                statistics.lastSubmittedAt(),
                answerCount
        );
    }


    @Transactional(readOnly = true)
    public CodeReviewSolutionResult getCodeReviewSolution(Long problemId) {
        //TODO: 기능 구현 완료 후, 커스텀 예외처리 진행 예정
        CodeReviewProblem problem = codeReviewProblemRepository.findByProblemId(problemId)
                .orElseThrow(() -> new IllegalArgumentException("문제를 찾을 수 없습니다. problemId: " + problemId));

        List<CodeReviewAnswer> answers = codeReviewAnswerRepository.findByProblemIdOrderByAnswerNumberAsc(problemId);

        List<CodeReviewSolution> solutions = answers.stream()
                .map(CodeReviewSolution::from)
                .toList();

        return CodeReviewSolutionResult.of(problem.getCorrectCount(), solutions);
    }


    @Transactional
    public void createCodeReviewProblem(CodeReviewProblemCreateCommand command, Long userId, String userName, String userEmail){

        ProblemBase problemBase = problemCommonService.saveProblemBase(ProblemType.CODE_REVIEW, command.baseInfo(), userId, userName, userEmail);

        Problem problem = problemCommonService.saveProblem(problemBase.getProblemId(), command.baseInfo());

        problemCommonService.saveTags(problemBase, command.baseInfo().tags());

        codeReviewProblemRepository.save(
                CodeReviewProblem.builder()
                        .problemId(problem.getProblemId())
                        .content(command.content())
                        .language(command.language())
                        .correctCount(command.correctCount())
                        .version(problem.getVersion())
                        .build()
        );


        if (command.answers() != null && !command.answers().isEmpty()) {
            List<CodeReviewAnswer> answers = command.answers().stream()
                    .map(answer -> CodeReviewAnswer.builder()
                            .problemId(problem.getProblemId())
                            .answerNumber(answer.answerNumber())
                            .answer(answer.answer())
                            .startLine(answer.startLine())
                            .endLine(answer.endLine())
                            .isCore(answer.isCore())
                            .version(problem.getVersion())
                            .build())
                    .toList();

            codeReviewAnswerRepository.saveAll(answers);
        }
    }
}
