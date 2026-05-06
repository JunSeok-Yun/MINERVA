package com.dumva.problem.core.problem.application;

import com.dumva.problem.core.problem.application.dto.intent.IntentProblemCreateCommand;
import com.dumva.problem.core.problem.application.dto.intent.IntentProblemResult;
import com.dumva.problem.core.problem.application.dto.intent.IntentSolution;
import com.dumva.problem.core.problem.application.dto.intent.IntentSolutionResult;
import com.dumva.problem.core.problem.application.dto.query.ProblemOffsetPageRequest;
import com.dumva.problem.core.problem.application.dto.query.ProblemOffsetPageResponse;
import com.dumva.problem.core.problem.application.dto.query.ProblemSearchRequest;
import com.dumva.problem.core.problem.domain.entity.*;
import com.dumva.problem.core.problem.domain.entity.intent.IntentQuestionAnswer;
import com.dumva.problem.core.problem.domain.entity.intent.IntentProblemCode;
import com.dumva.problem.core.problem.domain.repository.ProblemRepository;
import com.dumva.problem.core.problem.domain.repository.intent.IntentQuestionAnswerRepository;
import com.dumva.problem.core.problem.domain.repository.intent.IntentProblemCodeRepository;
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
public class IntentProblemService {

    private final ProblemCommonService problemCommonService;
    private final IntentProblemCodeRepository intentProblemCodeRepository;
    private final IntentQuestionAnswerRepository intentQuestionAnswerRepository;
    private final ProblemRepository problemRepository;
    private final SubmissionEvaluationClient submissionEvaluationClient;

    // TODO: 해당 메소드 리팩토링 진행 예정
    @Transactional(readOnly = true)
    public ProblemOffsetPageResponse getIntentProblems(ProblemSearchRequest request) {

        ProblemOffsetPageRequest pageRequest = request.toOffsetRequest();
        int pageSize = pageRequest.pageSize();

        // Pageable 생성 (Sort는 쿼리에서 처리하므로 unsorted 사용)
        Pageable pageable = PageRequest.of(
                pageRequest.page(),
                pageSize * 3
        );

        Page<ProblemListProjection> page =
                problemRepository.findIntentProblemsByPage(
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
                            projection.problemType().name(),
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
    public IntentProblemResult getIntentProblemDetails(Long problemId) {

        ProblemBase problemBase = problemCommonService.findProblemBase(problemId);
        Problem problem = problemCommonService.findProblem(problemId, true);
        List<String> tags = problemCommonService.findProblemTags(problemId);

        IntentProblemCode problemCode = intentProblemCodeRepository
                .findByProblemIdAndVersion(problemId, problem.getVersion())
                .orElseThrow(() -> new IllegalArgumentException("해당 번호의 문제에 대한 정보가 없습니다. problemId: " +  problemId));

        List<IntentQuestionAnswer> questions = intentQuestionAnswerRepository
                .findByProblemIdAndVersionOrderByQuestionNumberAsc(problemId, problem.getVersion());

        List<IntentProblemResult.Highlight> highlights = questions.stream()
                .map(question -> IntentProblemResult.Highlight.of(
                        question.getQuestionNumber(),
                        question.getStartLine(),
                        question.getEndLine(),
                        question.getQuestion()
                ))
                .toList();

        Long currentUserId = problemCommonService.resolveCurrentUserId();
        ProblemDetailStatistics statistics = submissionEvaluationClient
                .fetchProblemDetailStatistics(problemId, currentUserId);

        return IntentProblemResult.of(
                problemId,
                problemBase.getProblemNo(),
                problem.getTitle(),
                problemBase.getProblemType().name(),
                problemCode.getLanguage(),
                problemBase.getAuthorUserName(),
                tags,
                problem.getCreatedAt(),
                problem.getDescription(),
                problemCode.getContent(),
                statistics.submitStatus(),
                statistics.submitCount(),
                statistics.solvedCount(),
                statistics.solvedRate(),
                statistics.lastSubmittedAt(),
                highlights
        );
    }


    @Transactional(readOnly = true)
    public IntentSolutionResult getIntentSolution(Long problemId) {

        List<IntentQuestionAnswer> answers = intentQuestionAnswerRepository
                .findByProblemIdOrderByQuestionNumberAsc(problemId);

        if (answers.isEmpty()) {
            throw new IllegalArgumentException("문제를 찾을 수 없습니다. problemId: " + problemId);
        }

        List<IntentSolution> solutions = answers.stream()
                .map(IntentSolution::from)
                .toList();

        return IntentSolutionResult.of(solutions);
    }

    @Transactional
    public void createIntentProblem(IntentProblemCreateCommand command, Long userId, String userName, String userEmail){

        ProblemBase problemBase = problemCommonService.saveProblemBase(ProblemType.INTENT, command.baseInfo(), userId, userName, userEmail);

        Problem problem = problemCommonService.saveProblem(problemBase.getProblemId(), command.baseInfo());

        problemCommonService.saveTags(problemBase, command.baseInfo().tags());

        intentProblemCodeRepository.save(
                IntentProblemCode.builder()
                        .problemId(problem.getProblemId())
                        .content(command.content())
                        .language(command.language())
                        .version(1)
                        .build()
        );

        if (command.answers() != null && !command.answers().isEmpty()) {
            List<IntentQuestionAnswer> answers = command.answers().stream()
                    .map(answer -> IntentQuestionAnswer.builder()
                            .problemId(problem.getProblemId())
                            .questionNumber(answer.questionNumber())
                            .question(answer.question())
                            .answer(answer.answer())
                            .startLine(answer.startLine())
                            .endLine(answer.endLine())
                            .version(problem.getVersion())
                            .build())
                    .toList();

            intentQuestionAnswerRepository.saveAll(answers);
        }
    }


}
