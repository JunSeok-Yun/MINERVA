package com.dumva.problem.core.problem.application;

import com.dumva.common.context.UserContextHolder;
import com.dumva.problem.core.problem.application.dto.ProblemBaseInfo;
import com.dumva.problem.core.problem.application.dto.query.ProblemOffsetPageResponse;
import com.dumva.problem.core.problem.application.dto.query.ProblemSearchRequest;
import com.dumva.problem.core.problem.domain.entity.Problem;
import com.dumva.problem.core.problem.domain.entity.ProblemBase;
import com.dumva.problem.core.problem.domain.entity.ProblemTag;
import com.dumva.problem.core.problem.domain.entity.Tag;
import com.dumva.problem.core.problem.domain.repository.ProblemBaseRepository;
import com.dumva.problem.core.problem.domain.repository.ProblemRepository;
import com.dumva.problem.core.problem.domain.repository.ProblemTagRepository;
import com.dumva.problem.core.problem.domain.repository.TagRepository;
import com.dumva.problem.core.problem.domain.repository.projection.MyProblemProjection;
import com.dumva.problem.core.problem.domain.repository.projection.ProblemListProjection;
import com.dumva.problem.core.problem.infrastructure.redis.ProblemNumberGenerator;
import com.dumva.problem.core.problem.infrastructure.submission.dto.ProblemSummary;
import com.dumva.problem.core.problem.presentation.dto.MyProblemResponse;
import com.dumva.problem.core.problem.presentation.dto.TagListResponse;
import com.dumva.problem.global.constant.ProblemType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProblemCommonService {

    private final ProblemBaseRepository problemBaseRepository;
    private final ProblemRepository problemRepository;
    private final TagRepository tagRepository;
    private final ProblemTagRepository problemTagRepository;
    private final ProblemNumberGenerator problemNumberGenerator;

    @Transactional(readOnly = true)
    public ProblemOffsetPageResponse<MyProblemResponse> getMyProblems(String authorEmail, int page, int size) {

        // 페이징 설정 (최신순 정렬)
        Pageable pageable = PageRequest
                .of(page, size, Sort.by(Sort.Direction.DESC, "problemId"));

        // 문제 목록 조회
        Page<MyProblemProjection> problemPage = problemRepository.findMyProblems(authorEmail, pageable);

        List<MyProblemProjection> problems = problemPage.getContent();
        long totalCount = problemPage.getTotalElements();

        // 문제 ID 추출
        List<Long> problemIds = problems.stream()
                .map(MyProblemProjection::problemId)
                .toList();

        // 태그 정보 조회
        Map<Long, List<String>> tagsByProblemId = new HashMap<>();
        if (!problemIds.isEmpty()) {
            List<Object[]> tagResults = problemRepository.findTagsByProblemIds(problemIds);

            for (Object[] row : tagResults) {
                Long problemId = (Long) row[0];
                String tagName = (String) row[1];

                tagsByProblemId
                        .computeIfAbsent(problemId, k -> new ArrayList<>())
                        .add(tagName);
            }
        }
        List<MyProblemResponse> contents = problems.stream()
                .map(p -> MyProblemResponse.of(
                        p.problemId(),
                        p.problemNo(),
                        p.title(),
                        p.problemType(),
                        p.problemMode(),
                        tagsByProblemId.getOrDefault(p.problemId(), Collections.emptyList()),
                        p.status(),
                        p.createdAt()
                ))
                .toList();

        int totalPages = problemPage.getTotalPages();
        boolean hasNext = problemPage.hasNext();
        boolean hasPrevious = problemPage.hasPrevious();

        return ProblemOffsetPageResponse.of(
                contents,
                page,
                totalPages,
                totalCount,
                size,
                hasNext,
                hasPrevious
        );
    }

    /**
     * filePath를 분석하여 PROBLEM 또는 SOLUTION을 결정
     * "solution", "answer" 키워드가 경로에 포함되어 있으면
     SOLUTION, 그 외는 PROBLEM
     */
    public String checkProjectType(String filePath) {
        if (filePath == null) {
            return "PROBLEM";
        }

        String lowerPath = filePath.toLowerCase();

        if (lowerPath.contains("solution") ||
                lowerPath.contains("answer")) {
            return "SOLUTION";
        }

        return "PROBLEM";
    }

    public String exchangeFilePath(String filePath) {
        return filePath
                .replaceFirst("^debugging/(problem|solution|answer)/", "")
                .replaceFirst("^assignment/(problem|solution|answer)/", "");
    }


    @Transactional
    public ProblemBase saveProblemBase(ProblemType problemType, ProblemBaseInfo baseInfo, Long authorId, String authorName, String authorEmail) {
        long problemNo = problemNumberGenerator.generate();
        return problemBaseRepository.save(
                ProblemBase.from(problemNo, problemType, baseInfo, authorId, authorName, authorEmail));
    }

    @Transactional(readOnly = true)
    public TagListResponse getAllTags() {

        List<String> tagNames = tagRepository.findAllTagNames();
        return TagListResponse.of(tagNames);
    }

    @Transactional
    public void saveTags(ProblemBase problemBase, List<String> tags){

        if (tags == null || tags.isEmpty()){
            return ;
        }

        for (String tagName : tags){
            if (!StringUtils.hasText(tagName)) {
                continue;
            }

            Tag tag = tagRepository.findByTagName(tagName.toLowerCase())
                    .orElseGet(() -> tagRepository.save(
                            Tag.builder().tagName(tagName.toLowerCase()).build()
                    ));

            ProblemTag problemTag = ProblemTag.builder()
                    .problemId(problemBase.getProblemId())
                    .tagId(tag.getId())
                    .build();

            problemTagRepository.save(problemTag);
        }
    }

    @Transactional
    public Problem saveProblem(Long problemId, ProblemBaseInfo baseInfo){

        return problemRepository.save(
                Problem.from(problemId, baseInfo));
    }

    @Transactional(readOnly = true)
    public Problem findProblem(Long problemId, Boolean isCurrentVersion){

        return problemRepository.findByProblemIdAndIsCurrentVersion(problemId, isCurrentVersion)
                .orElseThrow(() -> new IllegalArgumentException(
                        "문제를 찾을 수 없습니다. problemId: " + problemId + ", isCurrentVersion: " + isCurrentVersion));
    }

    @Transactional(readOnly = true)
    public ProblemBase findProblemBase(Long problemId) {

        return problemBaseRepository.findByProblemId(problemId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "문제 기본 정보를 찾을 수 없습니다. problemId: " + problemId));
    }

    @Transactional(readOnly = true)
    public List<String> findProblemTags(Long problemId) {

        return problemTagRepository.findTagNamesByProblemId(problemId);
    }

    public boolean matchesTagFilter(ProblemListProjection projection, ProblemSearchRequest request) {
        if (!request.hasTags()) {
            return true;
        }

        List<String> problemTags = projection.tags();
        if (problemTags.isEmpty()) {
            return false;
        }

        if (request.useAndTagLogic()) {
            return request.getTags().stream()
                    .allMatch(tag -> problemTags.contains(tag.toLowerCase()));
        }

        return request.getTags().stream()
                .anyMatch(tag -> problemTags.contains(tag.toLowerCase()));
    }

    public boolean matchesSubmitStatusFilter(ProblemSummary summary, List<String> expectedStatuses) {
        if (summary.latestResult() == null) {
            return false;
        }

        String latest = summary.latestResult().toUpperCase(Locale.ROOT);
        return expectedStatuses.stream()
                .map(status -> status.toUpperCase(Locale.ROOT))
                .anyMatch(latest::equals);
    }

    public List<String> toTagList(String tags) {
        if (!StringUtils.hasText(tags)) {
            return Collections.emptyList();
        }

        return Arrays.stream(tags.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .map(String::toLowerCase)
                .collect(Collectors.toList());
    }

    public Long resolveCurrentUserId() {
        try {
            return UserContextHolder.getUserId();
        } catch (Exception e) {
            return null;
        }
    }
}
