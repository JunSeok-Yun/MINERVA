package com.dumva.exam.core.exam.application;

import com.dumva.exam.core.exam.application.dto.exam.ExamUpdateCommand;
import com.dumva.exam.core.problem.application.dto.ProblemRequest;
import com.dumva.exam.core.exam.application.dto.exam.ExamDraftData;
import com.dumva.exam.core.exam.application.dto.exam.ExamListItemResponse;
import com.dumva.exam.core.exam.application.dto.exam.ExamListResponse;
import com.dumva.exam.core.exam.domain.entity.exam.Exam;
import com.dumva.exam.core.exam.domain.entity.exam.ExamDraft;
import com.dumva.exam.core.exam.domain.entity.exam.ExamProblem;
import com.dumva.exam.core.exam.domain.repository.exam.ExamDraftRepository;
import com.dumva.exam.core.exam.domain.repository.exam.ExamProblemRepository;
import com.dumva.exam.core.exam.domain.repository.exam.ExamRepository;
import com.dumva.exam.core.exam.infrastructure.user.UserServiceClient;
import com.dumva.exam.core.problem.application.ProblemSaveStrategy;
import com.dumva.exam.global.constant.ExamStatus;
import com.dumva.exam.global.constant.ProblemType;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExamService {

    private final ExamRepository examRepository;
    private final ExamProblemRepository examProblemRepository;
    private final ExamDraftRepository examDraftRepository;
    private final Map<ProblemType, ProblemSaveStrategy> problemSaveStrategies;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    private final UserServiceClient userServiceClient;
    private final ExamProblemCommonService examProblemCommonService;
    /**
     * 임시저장을 정식 등록으로 전환
     */
    @Transactional
    public Long publishDraftToExam(Long authorId, String authorName,
                                   String authorEmail) {

        // 1. 임시저장 데이터 조회
        ExamDraft draft = examDraftRepository.findByAuthorUserId(authorId)
                .orElseThrow(() -> new IllegalArgumentException("임시저장된 시험이 없습니다."));

        // 2. JSON 파싱
        ExamDraftData draftData;

        try {
            draftData = objectMapper.readValue(draft.getDraftData(), ExamDraftData.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Draft 데이터 파싱 실패", e);
        }

        // 3. Exam 생성 (정식 등록, is_draft = false)
        Exam exam = Exam.builder()
                .examTitle(draftData.examTitle())
                .startTime(draftData.startTime())
                .endTime(draftData.endTime())
                .authorUserId(authorId)
                .authorUserName(authorName)
                .authorUserEmail(authorEmail)
                .isDraft(false)  // 정식 등록
                .build();

        examRepository.save(exam);

        // 4. 문제들 저장
        saveProblems(exam.getId(), draftData.problems(), authorId, authorName, authorEmail);

        // 5. 임시저장 삭제
        examDraftRepository.delete(draft);

        return exam.getId();
    }

    /**
     * 문제들 저장
     */
    private void saveProblems(Long examId, List<ProblemRequest> problems, Long authorId, String authorName, String authorEmail) {

        if (problems == null || problems.isEmpty()) {
            throw new IllegalArgumentException("최소 1개 이상의 문제가 필요합니다.");
        }

        List<ExamProblem> examProblems = new ArrayList<>();

        for (ProblemRequest problemRequest : problems) {
            // Strategy 조회 및 검증
            ProblemSaveStrategy strategy = problemSaveStrategies.get(problemRequest.problemType());
            if (strategy == null) {
                throw new IllegalArgumentException("지원하지 않는 문제 타입입니다: " + problemRequest.problemType());
            }

            // 문제 저장
            Long problemId = strategy.saveProblem(problemRequest,
                    authorId, authorName, authorEmail);

            // ExamProblem 매핑 객체 생성
            ExamProblem examProblem = ExamProblem.builder()
                    .examId(examId)
                    .problemId(problemId)
                    .problemNo(problemRequest.problemNo())
                    .build();
            examProblems.add(examProblem);
        }

        examProblemRepository.saveAll(examProblems);
    }

    /**
     * 진행 중인 시험 목록 조회 (SCHEDULED, IN_PROGRESS)
     */
    @Transactional(readOnly = true)
    public ExamListResponse getActiveExams() {

        LocalDateTime now = LocalDateTime.now();
        List<Exam> exams = examRepository.findActiveExams(now);
        List<ExamListItemResponse> examResponses = exams.stream()
                .map(exam -> {

                    // User 서비스에서 응시자 수 조회
                    int candidateCount = userServiceClient.getCandidateCount(exam.getId());

                    // 시험 상태 결정
                    ExamStatus status = determineExamStatus(exam, now, candidateCount);

                    return new ExamListItemResponse(
                            exam.getId(),
                            exam.getExamTitle(),
                            exam.getStartTime(),
                            exam.getEndTime(),
                            candidateCount,
                            status,
                            exam.getCreatedAt(),
                            exam.getUpdatedAt()
                    );
                })
                .toList();

        return ExamListResponse.of(examResponses);
    }

    /**
     * 준비 중인 시험 목록 조회 (DRAFT, CREATED, PREPARING)
     */
    public ExamListResponse getPreparedExams() {

        // 1. exams에서 CREATED, PREPARING 조회
        List<Exam> preparedExam = examRepository.findPreparedExams();

        // 2. CREATED, PREPARING 응답 생성
        List<ExamListItemResponse> preparedResponses = preparedExam.stream()
                .map(exam -> {
                    int candidateCount = userServiceClient.getCandidateCount(exam.getId());

                    // 로그 추가
                    log.info("시험 상태 판별 - examId: {}, candidateCount: {}", exam.getId(), candidateCount);

                    // CREATED (응시자 0명) vs PREPARING (응시자 1명 이상)
                    ExamStatus status = candidateCount == 0
                            ? ExamStatus.CREATED
                            : ExamStatus.PREPARING;
                    log.info("시험 상태 결정 - examId: {}, status: {}", exam.getId(), status);

                    return new ExamListItemResponse(
                            exam.getId(),
                            exam.getExamTitle(),
                            exam.getStartTime(),
                            exam.getEndTime(),
                            candidateCount,
                            status,
                            exam.getCreatedAt(),
                            exam.getUpdatedAt()
                    );
                })
                .toList();
        // 5. 합치기 (DRAFT + CREATED + PREPARING)
        List<ExamListItemResponse> allExams = new ArrayList<>();
        allExams.addAll(preparedResponses);

        return ExamListResponse.of(allExams);
    }

    /**
     * 시험 상태 결정 로직
     */
    private ExamStatus determineExamStatus(Exam exam, LocalDateTime now, int candidateCount) {

        // IN_PROGRESS: 시작 시간 <= 현재 < 종료 시간
        if (!now.isBefore(exam.getStartTime()) && now.isBefore(exam.getEndTime())) {
            return ExamStatus.IN_PROGRESS;
        }

        // SCHEDULED: 시작 전
        if (now.isBefore(exam.getStartTime())) {
            return ExamStatus.SCHEDULED;
        }

        return ExamStatus.SCHEDULED;
    }

    /**
     * 시험 확정
     */
    @Transactional
    public void confirmExam(Long examId, Long requestUserId) {

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new IllegalArgumentException("시험을 찾을 수 없습니다: " + examId));

        // 이미 확정된 시험 확인
        if (exam.getIsConfirmed()) {
            throw new IllegalStateException("이미 확정된 시험입니다.");
        }

        // 임시저장 상태 확인
        if (exam.getIsDraft()) {
            throw new IllegalStateException("임시저장 상태의 시험은 확정할 수 없습니다.");
        }

        // 시험 확정
        exam.confirm();
        examRepository.save(exam);
    }

    @Transactional
    public void updateExam(Long examId, ExamUpdateCommand command,
                           Long requestUserId) {

        // 1. 시험 조회
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new
                        IllegalArgumentException("시험을 찾을 수 없습니다: " + examId));

        // 2. 수정 가능 여부 검증
        examProblemCommonService.validateExamEditable(exam, requestUserId);

        // 3. 시험 기본 정보 업데이트
        exam.updateExamInfo(
                command.examTitle(),
                command.startTime(),
                command.endTime()
        );
        examRepository.save(exam);

        // 4. 기존 문제 매핑 전체 삭제
        examProblemRepository.deleteByExamId(examId);

        // 5. 새로운 문제 저장 (임시저장 로직과 동일)
        saveProblems(examId, command.problems(),
                exam.getAuthorUserId(), exam.getAuthorUserName(),
                exam.getAuthorUserEmail());

        log.info("시험 수정 완료 - examId: {}, userId: {}",
                examId, requestUserId);
    }
}
