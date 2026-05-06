package com.dumva.problem.core.problem.application;

import com.dumva.problem.core.problem.application.dto.FileEntry;
import com.dumva.problem.core.problem.application.dto.FileStructure;
import com.dumva.problem.core.problem.application.dto.FileStructureResponse;
import com.dumva.problem.core.problem.application.dto.assignment.AssignmentProblemCreateCommand;
import com.dumva.problem.core.problem.application.dto.assignment.AssignmentProblemDetailResult;
import com.dumva.problem.core.problem.application.dto.assignment.AssignmentSolutionResponse;
import com.dumva.problem.core.problem.application.dto.query.ProblemOffsetPageRequest;
import com.dumva.problem.core.problem.application.dto.query.ProblemOffsetPageResponse;
import com.dumva.problem.core.problem.application.dto.query.ProblemSearchRequest;
import com.dumva.problem.core.problem.domain.entity.assignment.AssignmentProblemCode;
import com.dumva.problem.core.problem.domain.entity.Problem;
import com.dumva.problem.core.problem.domain.entity.ProblemBase;
import com.dumva.problem.core.problem.domain.repository.ProblemRepository;
import com.dumva.problem.core.problem.domain.repository.assignment.AssignmentProblemCodeRepository;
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
public class AssignmentProblemService {

    private final ProblemCommonService problemCommonService;
    private final AssignmentProblemCodeRepository assignmentProblemCodeRepository;
    private final ProblemRepository problemRepository;
    private final SubmissionEvaluationClient submissionEvaluationClient;

    @Transactional(readOnly = true)
    public AssignmentProblemDetailResult getAssignmentProblemDetail(Long problemId) {

        // 1. 기본 문제 정보 조회
        ProblemBase problemBase = problemCommonService.findProblemBase(problemId);
        Problem problem = problemCommonService.findProblem(problemId, true);
        List<String> tags = problemCommonService.findProblemTags(problemId);

        // 2. projectType이 "PROBLEM"인 파일만 조회
        List<AssignmentProblemCode> problemFiles =
                assignmentProblemCodeRepository.findProblemFilesByProblemIdAndVersion(problemId, problem.getVersion());

        if (problemFiles.isEmpty()) {
            throw new IllegalArgumentException("해당 문제의 파일 정보가 없습니다. problemId: " + problemId);
        }

// 3. FileStructureResponse로 변환
        List<FileStructureResponse>
                fileStructures = problemFiles.stream()
                .map(file -> FileStructureResponse.of(
                                file.getFilePath(), file.getContent())).toList();

        // 4. 언어 정보 (모든 파일이 같은 언어 사용)
        String language = problemFiles.get(0).getLanguage();

        // 5. 제출 통계 정보 조회
        Long currentUserId = problemCommonService.resolveCurrentUserId();
        ProblemDetailStatistics statistics =
                submissionEvaluationClient.fetchProblemDetailStatistics(problemId, currentUserId);

        // 6. 응답 생성
        return AssignmentProblemDetailResult.of(
                problemBase.getProblemId(),
                problemBase.getProblemNo(),
                problem.getTitle(),
                problemBase.getProblemType().name(),
                language,
                problemBase.getAuthorUserName(),
                tags,
                problem.getCreatedAt(),
                problem.getDescription(),
                fileStructures,
                statistics.submitStatus(),
                statistics.submitCount(),
                statistics.solvedCount(),
                statistics.solvedRate(),
                statistics.lastSubmittedAt()
        );
    }

    @Transactional(readOnly = true)
    public ProblemOffsetPageResponse getAssignmentProblems(ProblemSearchRequest request) {

        ProblemOffsetPageRequest pageRequest = request.toOffsetRequest();
        int  pageSize = pageRequest.pageSize();;

        // Pageable 생성
        Pageable pageable = PageRequest.of(
                pageRequest.page(),
                pageSize * 3
        );

        // Page를 사용하여 한 번에 데이터와 totalCount 조회
        Page<ProblemListProjection> page =
                problemRepository.findAssignmentProblemsByPage(
                        request.hasSearch() ? request.getSearch() : null, pageable);

        List<ProblemListProjection> problems = page.getContent();
        long totalCount = page.getTotalElements();

        List<Long> allProblemIds = problems.stream()
                .map(ProblemListProjection::problemId)
                .toList();

        // 태그 정보 조회 및 매핑
        Map<Long, List<String>> tagsByProblemId = new HashMap<>();
        if (!allProblemIds.isEmpty()) {
            List<Object[]> tagResults = problemRepository.findTagsByProblemIds(allProblemIds);
            for (Object[] row : tagResults) {
                Long problemId = (Long) row[0];
                String tagName = (String) row[1];
                tagsByProblemId.computeIfAbsent(problemId, k -> new ArrayList<>()).add(tagName);
            }
        }
        List<ProblemListProjection> problemsWithTags =
                problems.stream().map(p -> new ProblemListProjection(
                                p.problemId(),
                                p.problemNo(),
                                p.problemType(),
                                p.title(),
                                p.description(),
                                tagsByProblemId.getOrDefault(p.problemId(), Collections.emptyList()),
                                p.language(),
                                p.status(),
                                p.createdAt()
                        )).toList();

        // 태그 필터링
        List<ProblemListProjection> tagFiltered =
                problemsWithTags.stream()
                        .filter(projection -> !request.hasTags() || problemCommonService.matchesTagFilter(projection, request))
                        .limit(pageSize)
                        .toList();

        List<Long> filteredProblemIds = tagFiltered.stream()
                .map(ProblemListProjection::problemId)
                .toList();

        // 제출 정보 조회
        Long currentUserId = problemCommonService.resolveCurrentUserId();

        Map<Long, ProblemSummary> summaries = filteredProblemIds.isEmpty()
                ? Collections.emptyMap() : submissionEvaluationClient.fetchProblemSummaries(filteredProblemIds, currentUserId);

        // 제출 상태 필터링
        List<ProblemListProjection> statusFiltered =
                request.hasSubmitStatusFilter() ? tagFiltered.stream()
                        .filter(projection ->
                                problemCommonService.matchesSubmitStatusFilter
                                        (summaries.getOrDefault(projection.problemId(),
                                                        ProblemSummary.empty(projection.problemId())),
                                        request.getFilterSubmitStatus()))
                        .toList()
                        : tagFiltered;

        // 최종 응답 생성
        List<ProblemListResponse> contents = statusFiltered.stream()
                .map(projection -> {
                    ProblemSummary summary = summaries.getOrDefault(
                            projection.problemId(), ProblemSummary.empty(projection.problemId())
                    );

                    return ProblemListResponse.of(
                            projection.problemId(),
                            projection.problemNo(),
                            projection.title(),
                            ProblemType.ASSIGNMENT.name(),
                            projection.tags(),
                            projection.language(),
                            summary.totalSubmissions(),
                            summary.passedSubmissions(),
                            summary.passRate(),
                            summary.latestResult() != null ? summary.latestResult() : "NONE",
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

    /**
     * Assignment 문제의 Solution 파일들을 조회하여 반환
     *
     * @param problemId 문제 ID
     * @return AssignmentSolutionResponse
     */
    @Transactional(readOnly = true)
    public AssignmentSolutionResponse getAssignmentSolution(Long problemId) {

        // 1. 문제 존재 여부 확인 및 현재 버전 조회
        Problem problem = problemCommonService.findProblem(problemId, true);
        Integer currentVersion = problem.getVersion();

        // 2. Solution 프로젝트 파일만 조회
        List<AssignmentProblemCode> solutionFiles =
                assignmentProblemCodeRepository.findSolutionFilesByProblemIdAndVersion(problemId, currentVersion);

        // 3. 파일이 없으면 예외 발생
        if (solutionFiles.isEmpty()) {
            throw new IllegalArgumentException("해당 문제의 Solution 파일이 없습니다. problemId: " + problemId);
        }

        // 4. 언어 정보 추출 (모든 파일이 같은 언어 사용)
        String language = solutionFiles.getFirst().getLanguage();

        // 5. FileEntry 리스트로 변환
        List<FileEntry> files = solutionFiles.stream()
                .map(file -> new FileEntry(file.getFilePath(), file.getContent()))
                .toList();

        // 6. 응답 생성
        return AssignmentSolutionResponse.of(problemId, language, files);
    }


    @Transactional
    public void createAssignmentProblem(AssignmentProblemCreateCommand command, Long userId, String userName, String userEmail) {

        ProblemBase problemBase = problemCommonService.saveProblemBase(ProblemType.ASSIGNMENT,command.baseInfo(), userId, userName, userEmail);
        Long problemId = problemBase.getProblemId();

        Problem problem = problemCommonService.saveProblem(problemId, command.baseInfo());
        Integer version = problem.getVersion();

        problemCommonService.saveTags(problemBase, command.baseInfo().tags());

        saveAssignmentProblemCodes(problemId, version, command.language(), command.fileStructures());
    }

    private void saveAssignmentProblemCodes(Long problemId, Integer version, String language, List<FileStructure> fileStructures) {

        List<AssignmentProblemCode> codes = fileStructures.stream()
                .map(file -> AssignmentProblemCode.of(
                        problemId,
                        version,
                        problemCommonService.checkProjectType(file.filePath()),
                        problemCommonService.exchangeFilePath(file.filePath()),
                        file.content(),
                        language
                ))
                .toList();
        assignmentProblemCodeRepository.saveAll(codes);
    }
}
