package com.dumva.examsubeval.application;

import com.dumva.common.exception.DumvaException;
import com.dumva.examsubeval.application.dto.grading.CandidateListResult;
import com.dumva.examsubeval.application.dto.grading.ExamListResult;
import com.dumva.examsubeval.application.dto.grading.ExamStatisticsResult;
import com.dumva.examsubeval.application.dto.grading.GradeProblemCommand;
import com.dumva.examsubeval.application.dto.grading.GradingPageResult;
import com.dumva.examsubeval.domain.GradingStatus;
import com.dumva.examsubeval.domain.entity.mongo.CandidateSubmissionData;
import com.dumva.examsubeval.domain.entity.mongo.ExamSnapshot;
import com.dumva.examsubeval.domain.entity.submission.CandidateExamResult;
import com.dumva.examsubeval.domain.entity.submission.ProblemGrading;
import com.dumva.examsubeval.domain.repository.CandidateExamResultRepository;
import com.dumva.examsubeval.domain.repository.CandidateSubmissionDataRepository;
import com.dumva.examsubeval.domain.repository.ExamSnapshotRepository;
import com.dumva.examsubeval.domain.repository.ProblemGradingRepository;
import com.dumva.examsubeval.global.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GradingService {

    private final ProblemGradingRepository problemGradingRepository;
    private final CandidateExamResultRepository candidateExamResultRepository;
    private final ExamSnapshotRepository examSnapshotRepository;
    private final CandidateSubmissionDataRepository candidateSubmissionDataRepository;

    /**
     * 문제 채점 및 시험 결과 업데이트
     */
    @Transactional
    public void gradeProblem(GradeProblemCommand command) {
        log.info("Grading problem - examId: {}, candidateId: {}, problemId: {}",
                command.getExamId(), command.getCandidateId(), command.getProblemId());

        // 1. 해당 응시자의 해당 시험에 대한 모든 문제 채점 정보 조회
        List<ProblemGrading> allGradings = problemGradingRepository.findByExamIdAndCandidateInfo_CandidateId(
                command.getExamId(),
                command.getCandidateId()
        );

        // 2. 채점할 문제 찾기
        ProblemGrading problemGrading = allGradings.stream()
                .filter(g -> g.getProblemId().equals(command.getProblemId()))
                .findFirst()
                .orElseThrow(() -> {
                    log.error("ProblemGrading not found - examId: {}, candidateId: {}, problemId: {}",
                            command.getExamId(), command.getCandidateId(), command.getProblemId());
                    return new DumvaException(ErrorCode.PROBLEM_GRADING_NOT_FOUND);
                });

        // 3. 문제 채점 정보 업데이트
        problemGrading.updateGrading(
                command.getCorrectQuestionCount(),
                command.getPassed(),
                command.getGraderId()
        );

        // 4. 해당 응시자의 시험 전체 채점 결과 계산 하기
        int correctProblemCount = 0;
        boolean isGradingEnded = true;

        for (ProblemGrading grading : allGradings) {
            if (Boolean.TRUE.equals(grading.getPassed())) {
                correctProblemCount++;
            }
            if (grading.getGradingStatus() == GradingStatus.PENDING) {
                isGradingEnded = false;
            }
        }

        // 5. 시험 전체 채점 상태 설정
        GradingStatus examGradingStatus = isGradingEnded ? GradingStatus.GRADED : GradingStatus.GRADING;

        // 6. 합격 기준 설정하기
        // TODO: 시험 정보의 합격 기준 확인 필요
        boolean examPassed = examGradingStatus == GradingStatus.GRADED &&
                             correctProblemCount > 0;

        // 7. 응시자 시험 결과 업데이트
        CandidateExamResult examResult = candidateExamResultRepository
                .findByExamIdAndCandidateInfo_CandidateId(command.getExamId(), command.getCandidateId())
                .orElseThrow(() -> {
                    log.error("CandidateExamResult not found - examId: {}, candidateId: {}",
                            command.getExamId(), command.getCandidateId());
                    return new DumvaException(ErrorCode.CANDIDATE_EXAM_RESULT_NOT_FOUND);
                });

        examResult.updateResult(correctProblemCount, examGradingStatus, examPassed);

        log.info("Grading completed - examId: {}, candidateId: {}, correctCount: {}/{}, status: {}, passed: {}",
                command.getExamId(), command.getCandidateId(),
                correctProblemCount, examResult.getTotalProblemCount(),
                examGradingStatus, examPassed);
    }

    /**
     * 채점 페이지 데이터 조회
     * 문제 스냅샷, 응시자 제출물, 채점 정보를 조합하여 반환
     */
    public GradingPageResult getGradingPage(Long examId, Long candidateId) {
        log.info("Fetching grading page - examId: {}, candidateId: {}", examId, candidateId);

        // 1. 문제 스냅샷 조회
        List<ExamSnapshot> problemSnapshots = examSnapshotRepository.findByExamId(examId);
        if (problemSnapshots.isEmpty()) {
            throw new DumvaException(ErrorCode.EXAM_PROBLEM_SNAPSHOT_NOT_FOUND);
        }

        // 2. 채점 정보 조회 및 데이터 준비
        List<ProblemGrading> gradings = problemGradingRepository
                .findByExamIdAndCandidateInfo_CandidateId(examId, candidateId);

        Map<Long, ProblemGrading> gradingMap = new java.util.HashMap<>();
        List<String> submissionDataIds = new java.util.ArrayList<>();
        String candidateName = null;
        String candidateEmail = null;

        for (ProblemGrading grading : gradings) {
            gradingMap.put(grading.getProblemId(), grading);

            if (grading.getSubmissionDataId() != null) {
                submissionDataIds.add(grading.getSubmissionDataId());
            }

            if (candidateName == null) {
                candidateName = grading.getCandidateInfo().getCandidateName();
                candidateEmail = grading.getCandidateInfo().getCandidateEmail();
            }
        }

        // 3. 제출물 일괄 조회
        Map<String, CandidateSubmissionData> submissionByIdMap =
                candidateSubmissionDataRepository.findAllById(submissionDataIds).stream()
                        .collect(Collectors.toMap(CandidateSubmissionData::getId, s -> s));

        // 4. 문제별 데이터 조합
        List<GradingPageResult.ProblemGradingData> problemDataList = problemSnapshots.stream()
                .map(snapshot -> {
                    ProblemGrading grading = gradingMap.get(snapshot.getProblemId());
                    CandidateSubmissionData submission = grading != null ?
                            submissionByIdMap.get(grading.getSubmissionDataId()) : null;

                    return GradingPageResult.ProblemGradingData.from(snapshot, submission, grading);
                })
                .toList();

        return GradingPageResult.of(
                examId,
                candidateId,
                candidateName,
                candidateEmail,
                problemDataList
        );
    }

    /**
     * 시험 응시자 목록 조회
     * 시험의 모든 응시자와 채점 현황을 반환
     */
    public CandidateListResult getCandidateList(Long examId) {
        log.info("Fetching candidate list - examId: {}", examId);

        List<CandidateExamResult> examResults = candidateExamResultRepository.findByExamId(examId);

        return CandidateListResult.of(examId, examResults);
    }

    /**
     * 시험 목록 조회
     * 모든 완료된 시험 정보와 응시자 현황을 반환
     */
    public ExamListResult getExamList() {
        log.info("Fetching exam list");

        List<ExamSnapshot> allSnapshots = examSnapshotRepository.findAll();
        List<CandidateExamResult> allExamResults = candidateExamResultRepository.findAll();

        return ExamListResult.of(allSnapshots, allExamResults);
    }

    /**
     * 시험 통계 조회
     * 완료된 시험에 대한 통계 정보를 반환
     */
    public ExamStatisticsResult getExamStatistics(Long examId) {
        log.info("Fetching exam statistics - examId: {}", examId);

        // 1. 응시자 시험 결과 조회
        List<CandidateExamResult> examResults = candidateExamResultRepository.findByExamId(examId);

        if (examResults.isEmpty()) {
            throw new DumvaException(ErrorCode.CANDIDATE_EXAM_RESULT_NOT_FOUND);
        }

        // 2. 전체 응시자 통계 계산
        int totalCandidateCount = examResults.size();
        int submittedCount = examResults.size(); // 이미 제출한 사람들만 저장되어 있음
        int passedCount = (int) examResults.stream()
                .filter(result -> Boolean.TRUE.equals(result.getPassed()))
                .count();
        int failedCount = (int) examResults.stream()
                .filter(result -> Boolean.FALSE.equals(result.getPassed()))
                .count();

        // 3. 평균 정답 문제 수 계산
        double averageCorrectProblemCount = examResults.stream()
                .mapToInt(result -> result.getCorrectProblemCount() != null ? result.getCorrectProblemCount() : 0)
                .average()
                .orElse(0.0);

        // 4. 문제별 통계 계산
        List<ExamSnapshot> problemSnapshots = examSnapshotRepository.findByExamIdOrderByProblemIdAsc(examId);

        List<ExamStatisticsResult.ProblemStatistics> problemStatistics = problemSnapshots.stream()
                .map(snapshot -> {
                    // 해당 문제의 모든 채점 데이터 조회
                    List<ProblemGrading> problemGradings = problemGradingRepository
                            .findByExamIdAndProblemId(examId, snapshot.getProblemId());

                    // 평균 정답 개수 계산
                    double averageCorrectQuestionCount = problemGradings.stream()
                            .mapToInt(grading -> grading.getCorrectQuestionCount() != null ?
                                    grading.getCorrectQuestionCount() : 0)
                            .average()
                            .orElse(0.0);

                    return ExamStatisticsResult.ProblemStatistics.of(
                            snapshot.getProblemId(),
                            snapshot.getTitle(),
                            snapshot.getProblemType(),
                            averageCorrectQuestionCount,
                            snapshot.getTotalQuestionCount()
                    );
                })
                .toList();

        return ExamStatisticsResult.of(
                examId,
                totalCandidateCount,
                submittedCount,
                passedCount,
                failedCount,
                averageCorrectProblemCount,
                problemStatistics
        );
    }
}
