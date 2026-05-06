package com.dumva.problem.core.problem.application;

import com.dumva.problem.core.problem.application.dto.FileStructureResponse;
import com.dumva.problem.core.problem.application.dto.debugging.*;
import com.dumva.problem.core.problem.application.dto.FileStructure;
import com.dumva.problem.core.problem.application.dto.query.ProblemOffsetPageRequest;
import com.dumva.problem.core.problem.application.dto.query.ProblemOffsetPageResponse;
import com.dumva.problem.core.problem.application.dto.query.ProblemSearchRequest;
import com.dumva.problem.core.problem.domain.entity.debugging.DebuggingProblemCode;
import com.dumva.problem.core.problem.domain.entity.debugging.DebuggingTestCase;
import com.dumva.problem.core.problem.domain.entity.Problem;
import com.dumva.problem.core.problem.domain.entity.ProblemBase;
import com.dumva.problem.core.problem.domain.repository.ProblemRepository;
import com.dumva.problem.core.problem.domain.repository.debugging.DebuggingProblemCodeRepository;
import com.dumva.problem.core.problem.domain.repository.debugging.DebuggingTestCaseRepository;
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
public class DebuggingProblemService {

    private final ProblemCommonService problemCommonService;
    private final DebuggingProblemCodeRepository debuggingProblemCodeRepository;
    private final DebuggingTestCaseRepository debuggingTestCaseRepository;
    private final ProblemRepository problemRepository;
    private final SubmissionEvaluationClient submissionEvaluationClient;

    @Transactional(readOnly = true)
    public DebuggingSolutionResponse getDebuggingSolution(Long problemId) {
        // 1. 문제 존재 여부 확인 및 현재 버전 조회
        Problem problem = problemCommonService.findProblem(problemId, true);
        Integer currentVersion = problem.getVersion();

        // 2. 언어 정보 조회 (아무 코드 파일 하나에서 추출)
        DebuggingProblemCode codeFile =
                debuggingProblemCodeRepository
                        .findProblemFilesByProblemIdAndVersion(problemId, currentVersion)
                        .stream()
                        .findFirst()
                        .orElseThrow(() -> new IllegalArgumentException("해당 문제의 코드 파일이 없습니다. problemId: " + problemId));

        String language = codeFile.getLanguage();

        // 3. 모든 테스트케이스 조회 (isHidden 포함)
        List<DebuggingTestCase> allTestCases =
                debuggingTestCaseRepository.findByProblemIdAndVersion(problemId, currentVersion);

        if (allTestCases.isEmpty()) {
            throw new IllegalArgumentException("해당 문제의 테스트케이스가 없습니다. problemId: " + problemId);
        }

        // 4. 첫 번째 테스트케이스에서 timeout, memoryLimit추출
        // (모든 테스트케이스가 동일한 값을 가지므로 첫번째에서 추출)
        DebuggingTestCase firstTestCase = allTestCases.getFirst();
        int timeoutMs = firstTestCase.getTimeoutMs();
        int memoryLimitMb = firstTestCase.getMemoryLimitMb();

        // 5. ExecutionData 리스트로 변환 (모든테스트케이스, isHidden 포함)
        List<ExecutionData> executionDataList =
                allTestCases.stream().map(tc -> new ExecutionData(
                                tc.getInputData(),
                                tc.getOutputData(),
                                tc.getIsHidden()
                        ))
                        .toList();

        // 6. 응답 생성
        return DebuggingSolutionResponse.of(
                problemId,
                language,
                timeoutMs,
                memoryLimitMb,
                executionDataList
        );
    }

    @Transactional(readOnly = true)
    public ProblemOffsetPageResponse getDebuggingProblems(ProblemSearchRequest request) {

        ProblemOffsetPageRequest pageRequest = request.toOffsetRequest();
        int pageSize = pageRequest.pageSize();

        // Pageable 생성
        Pageable pageable = PageRequest.of(pageRequest.page(), pageSize * 3);

        // Page를 사용하여 한 번에 데이터와 totalCount 조회
        Page<ProblemListProjection> page =
                problemRepository.findDebuggingProblemsByPage(request.hasSearch() ? request.getSearch() : null, pageable);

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
                        .filter(projection -> !request.hasTags() ||
                                problemCommonService.matchesTagFilter(projection, request))
                        .limit(pageSize)
                        .toList();

        List<Long> filteredProblemIds = tagFiltered.stream()
                .map(ProblemListProjection::problemId)
                .toList();

        // 제출 정보 조회
        Long currentUserId = problemCommonService.resolveCurrentUserId();

        Map<Long, ProblemSummary> summaries = filteredProblemIds.isEmpty() ? Collections.emptyMap() :
                submissionEvaluationClient.fetchProblemSummaries(filteredProblemIds, currentUserId);

        // 제출 상태 필터링
        List<ProblemListProjection> statusFiltered =
                request.hasSubmitStatusFilter() ? tagFiltered.stream()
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
                    ProblemSummary summary = summaries.getOrDefault(projection.problemId(), ProblemSummary.empty(projection.problemId())
                    );

                    return ProblemListResponse.of(
                            projection.problemId(),
                            projection.problemNo(),
                            projection.title(),
                            ProblemType.DEBUGGING.name(),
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

    @Transactional(readOnly = true)
    public DebuggingProblemDetailResult getDebuggingProblemDetail(Long problemId) {

        // 1. 기본 문제 정보 조회
        ProblemBase problemBase = problemCommonService.findProblemBase(problemId);
        Problem problem = problemCommonService.findProblem(problemId, true);
        List<String> tags = problemCommonService.findProblemTags(problemId);

        // 2. projectType이 "PROBLEM"인 파일만 조회
        List<DebuggingProblemCode> problemFiles =  debuggingProblemCodeRepository.findProblemFilesByProblemIdAndVersion(problemId, problem.getVersion());

        if (problemFiles.isEmpty()) {
            throw new IllegalArgumentException("해당 문제의 파일 정보가 없습니다. problemId: " + problemId);
        }

        // 3. FileStructureResponse로 변환
        List<FileStructureResponse> fileStructures = problemFiles.stream()
                .map(file -> FileStructureResponse.of(file.getFilePath(), file.getContent()))
                .toList();

        // 4. 언어 정보 (모든 파일이 같은 언어 사용)
        String language = problemFiles.getFirst().getLanguage();

        // 5. 테스트케이스 조회 (추가)
        List<DebuggingTestCase> allTestCases = debuggingTestCaseRepository
                .findByProblemIdAndVersion(problemId, problem.getVersion());

        // 6. timeoutMs, memoryLimitMb 추출 (첫 번째테스트케이스에서)
        DebuggingTestCase firstTestCase = allTestCases.getFirst();
        Integer timeoutMs = firstTestCase.getTimeoutMs();
        Integer memoryLimitMb = firstTestCase.getMemoryLimitMb();

        // 7. isHidden=false인 테스트케이스만 필터링하여 TestCaseResponse로 변환
        List<TestCaseResponse> publicTestCases = allTestCases.stream()
                .filter(tc -> !tc.getIsHidden())
                .map(tc -> TestCaseResponse.of(
                        tc.getTestCaseNumber(),
                        tc.getInputData(),
                        tc.getOutputData()
                ))
                .toList();

        // 8. 제출 통계 정보 조회
        Long currentUserId = problemCommonService.resolveCurrentUserId();
        ProblemDetailStatistics statistics = submissionEvaluationClient.fetchProblemDetailStatistics(problemId, currentUserId);

        // 9. 응답 생성
        return DebuggingProblemDetailResult.of(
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
                timeoutMs,
                memoryLimitMb,
                publicTestCases,
                statistics.submitStatus(),
                statistics.submitCount(),
                statistics.solvedCount(),
                statistics.solvedRate(),
                statistics.lastSubmittedAt()
        );

    }

    @Transactional
    public void createDebuggingProblem(DebuggingProblemCreateCommand command, Long userId, String userName, String userEmail){

        ProblemBase problemBase = problemCommonService.saveProblemBase(ProblemType.DEBUGGING, command.baseInfo(), userId, userName, userEmail);
        Long problemId = problemBase.getProblemId();

        Problem problem = problemCommonService.saveProblem(problemId, command.baseInfo());
        Integer version = problem.getVersion();

        problemCommonService.saveTags(problemBase, command.baseInfo().tags());

        saveDebuggingProblemCodes(problemId, version, command.language(), command.fileStructures());

        saveTestCases(problemId, version, command.timeoutMs(), command.memoryLimitMb(), command.testCases());
    }

     private void saveDebuggingProblemCodes(Long problemId, Integer version, String language, List<FileStructure> fileStructures) {

        List<DebuggingProblemCode> codes = fileStructures.stream()
                .map(file -> DebuggingProblemCode.of(
                        problemId,
                        version,
                        problemCommonService.checkProjectType(file.filePath()),
                        problemCommonService.exchangeFilePath(file.filePath()),
                        file.content(),
                        language
                ))
                .toList();

        debuggingProblemCodeRepository.saveAll(codes);
     }

    private void saveTestCases(
            Long problemId,
            Integer version,
            Integer timeoutMs,
            Integer memoryLimitMb,
            List<TestCaseCommand> testCaseCommands) {
        if (testCaseCommands == null || testCaseCommands.isEmpty()) {
            return;
        }

        List<DebuggingTestCase> testCases = testCaseCommands.stream()
                        .map(request -> DebuggingTestCase.from(
                                problemId,
                                version,
                                request.testCaseNumber(),
                                request.isHidden(),
                                timeoutMs,
                                memoryLimitMb,
                                request.inputData(),
                                request.outputData()
                        ))
                        .toList();

        debuggingTestCaseRepository.saveAll(testCases);
    }
}
