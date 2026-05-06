package com.dumva.examsubeval.application;

import com.dumva.common.exception.DumvaException;
import com.dumva.examsubeval.application.dto.exam.InitializeExamCommand;
import com.dumva.examsubeval.domain.entity.mongo.CandidateSubmissionData;
import com.dumva.examsubeval.domain.entity.mongo.ExamSnapshot;
import com.dumva.examsubeval.domain.entity.submission.CandidateExamResult;
import com.dumva.examsubeval.domain.entity.submission.ProblemGrading;
import com.dumva.examsubeval.domain.repository.CandidateExamResultRepository;
import com.dumva.examsubeval.domain.repository.CandidateSubmissionDataRepository;
import com.dumva.examsubeval.domain.repository.ExamSnapshotRepository;
import com.dumva.examsubeval.domain.repository.ProblemGradingRepository;
import com.dumva.examsubeval.global.ErrorCode;
import com.dumva.examsubeval.infrastructure.examploblem.ProblemClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * 시험 종료 후 채점 준비를 위한 초기화 서비스
 * 시험이 종료되면 다음 작업을 수행
 * 1. 시험 및 문제 정보를 스냅샷으로 저장
 * 2. 모든 응시자의 최종 제출물을 기반으로 채점 정보를 초기화
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InitializationService {

    private final ExamSnapshotRepository examSnapshotRepository;
    private final CandidateSubmissionDataRepository candidateSubmissionDataRepository;
    private final CandidateExamResultRepository candidateExamResultRepository;
    private final ProblemGradingRepository problemGradingRepository;
    private final ProblemClient problemClient;

    /**
     * 시험 초기화
     * 1. 시험 및 문제 스냅샷 저장 (시험 메타데이터 포함)
     * 2. 채점 초기화 (CandidateExamResult, ProblemGrading 생성)
     */
    @Transactional
    public void initializeExam(InitializeExamCommand command) {
        Long examId = command.getExamId();
        log.info("Initializing exam - examId: {}, examTitle: {}, problemCount: {}",
                examId, command.getExamTitle(), command.getProblems().size());

        // 0. 이미 초기화된 시험인지 확인
        if (examSnapshotRepository.existsByExamId(examId)) {
            log.warn("Exam already initialized - examId: {}", examId);
            throw new DumvaException(ErrorCode.EXAM_ALREADY_EXISTS);
        }

        // 1. 시험 스냅샷 저장 (각 문제마다 시험 메타데이터 포함)
        List<ExamSnapshot> snapshots = command.getProblems().stream()
                .map(problemData -> problemData.toSnapshot(
                        examId,
                        command.getAuthorId(),
                        command.getExamTitle(),
                        command.getExamStartTime(),
                        command.getExamEndTime()
                ))
                .toList();
        examSnapshotRepository.saveAll(snapshots);
        log.info("Exam snapshots saved - examId: {}, examTitle: {}, snapshotCount: {}",
                examId, command.getExamTitle(), snapshots.size());

        // 2. 채점 초기화 (모든 응시자의 최종 제출물 기반)
        initializeGrading(examId, command.getProblems());
        log.info("Grading initialized - examId: {}", examId);

        log.info("Exam initialization completed - examId: {}", examId);
    }

    /**
     * 채점 초기화
     * 모든 응시자의 최종 제출물을 기반으로 CandidateExamResult와 ProblemGrading 엔티티 생성
     */
    private void initializeGrading(Long examId, List<InitializeExamCommand.ProblemData> problems) {
        // 1. 각 응시자의 각 문제에 대한 최종 제출물 가져오기
        List<CandidateSubmissionData> latestSubmissions = candidateSubmissionDataRepository
                .findLatestSubmissionsByExamId(examId);

        // 2. 응시자별로 그룹핑
        Map<Long, List<CandidateSubmissionData>> submissionsByCandidateId = latestSubmissions.stream()
                .collect(Collectors.groupingBy(CandidateSubmissionData::getCandidateId));

        // 3. 각 문제별 총 질문 개수 가져오기 - Assignment, Debug의 경우는 테스트 케이스
        Map<Long, Integer> totalQuestionCountMap = problems.stream()
                .collect(Collectors.toMap(
                        InitializeExamCommand.ProblemData::getProblemId,
                        InitializeExamCommand.ProblemData::getTotalQuestionCount
                ));

        // 4. 응시자별로 CandidateExamResult와 ProblemGrading 생성
        submissionsByCandidateId.forEach((candidateId, submissions) -> {
            // 4-1. 응시자 정보 추출
            CandidateSubmissionData firstSubmission = submissions.getFirst();
            String candidateName = firstSubmission.getCandidateName();
            String candidateEmail = firstSubmission.getCandidateEmail();

            // 4-2. 가장 늦은 제출 시간 찾기 - 해당 시험의 가장 마지막 제출 시간 찾기 위해
            LocalDateTime latestSubmittedAt = submissions.stream()
                    .map(CandidateSubmissionData::getSubmittedAt)
                    .max(LocalDateTime::compareTo)
                    .orElse(null);

            // 4-3. CandidateExamResult 생성
            CandidateExamResult examResult = CandidateExamResult.init(
                    candidateId,
                    candidateName,
                    candidateEmail,
                    examId,
                    problems.size(),
                    latestSubmittedAt
            );
            candidateExamResultRepository.save(examResult);

            // 4-4. 각 문제별 ProblemGrading 생성
            submissions.forEach(submission -> {
                ProblemGrading grading = ProblemGrading.of(
                        candidateId,
                        candidateName,
                        candidateEmail,
                        examId,
                        submission.getProblemId(),
                        submission.getProblemType(),
                        submission.getId(),
                        totalQuestionCountMap.get(submission.getProblemId()),
                        submission.getSubmittedAt()
                );
                problemGradingRepository.save(grading);
            });

            log.info("Initialized grading for candidate - examId: {}, candidateId: {}, problemCount: {}",
                    examId, candidateId, submissions.size());
        });

        log.info("Grading initialization completed - examId: {}, candidateCount: {}",
                examId, submissionsByCandidateId.size());
    }
}
