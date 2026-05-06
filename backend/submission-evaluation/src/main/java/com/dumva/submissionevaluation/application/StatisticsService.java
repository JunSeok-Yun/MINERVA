package com.dumva.submissionevaluation.application;

import com.dumva.submissionevaluation.domain.entity.Submission;
import com.dumva.submissionevaluation.domain.repository.SubmissionRepository;
import com.dumva.submissionevaluation.domain.repository.dto.ProblemStatisticsDto;
import com.dumva.submissionevaluation.domain.repository.dto.UserProblemStatusDto;
import com.dumva.submissionevaluation.presentation.dto.StatisticsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatisticsService {
    private final SubmissionRepository submissionRepository;

    public List<StatisticsResponse> getProblemStatistics(List<Long> problemIds, Long userId) {
        // 1. 해당 문제 리스트의 통계들 가져오기
        List<ProblemStatisticsDto> statistics = submissionRepository.findStatisticsByProblemIds(problemIds, Submission.EvaluationResult.PASS);

        // 2. 문제 번호별로 map 만들기
        Map<Long, ProblemStatisticsDto> statsMap = statistics.stream().collect(Collectors.toMap(ProblemStatisticsDto::problemId, stat -> stat));

        // 3. 사용자가 제출한 문제의 상태 조회
        Map<Long, Boolean> userStatusMap = Collections.emptyMap();
        if (userId != null) {
            userStatusMap = submissionRepository.findUserProblemStatus(problemIds, userId, Submission.EvaluationResult.PASS)
                    .stream().collect(Collectors.toMap(UserProblemStatusDto::problemId, UserProblemStatusDto::hasPassed));
        }

        // 4. 최종 response 만들기
        // 람다 식에 사용하기 위해 final로 설정
        final Map<Long, Boolean> finalUserStatusMap = userStatusMap;
        return problemIds.stream().map(problemId -> {
            // 4-1. 최초의 problemId로 제출 이력이 없으면 0으로 반환해주기
            ProblemStatisticsDto stat = statsMap.getOrDefault(problemId, ProblemStatisticsDto.none(problemId));
            // 4-2. 문제 제출에 대한 passed 값 적용하기
            Boolean passed = finalUserStatusMap.get(problemId);

            return StatisticsResponse.of(problemId, stat.totalCount(), stat.correctCount(), passed);
        }).collect(Collectors.toList());
    }
}

