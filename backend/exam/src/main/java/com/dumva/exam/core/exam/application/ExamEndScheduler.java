package com.dumva.exam.core.exam.application;

import com.dumva.exam.core.exam.domain.entity.exam.Exam;
import com.dumva.exam.core.exam.domain.repository.exam.ExamRepository;
import com.dumva.exam.core.exam.infrastructure.grading.GradingServiceClient;
import com.dumva.exam.core.exam.infrastructure.grading.dto.GradingInitializationRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ExamEndScheduler {

    private final ExamRepository examRepository;
    private final GradingServiceClient gradingServiceClient;
    private final ExamGradingMapper examGradingMapper;

    /**
     * 매 1분마다 실행하여 종료된 시험을 찾아 채점 초기화 요청
     * cron: "초 분 시 일 월 요일"
     */
    @Scheduled(cron = "0 * * * * *")  // 매 분 0초에 실행
    @Transactional
    public void processEndedExams() {
        LocalDateTime now = LocalDateTime.now();

        // 1. 종료된 시험 조회 (종료 시간이 현재보다 이전이고, 채점 초기화가 안된 시험)
        List<Exam> endedExams = examRepository.findEndedExamsNotInitialized(now);

        if (endedExams.isEmpty()) {
            return;
        }

        log.info("종료된 시험 {}개 발견, 채점 초기화 시작", endedExams.size());

        // 2. 각 시험에 대해 채점 초기화 요청
        for (Exam exam : endedExams) {
            try {
                // 2-1. 요청 DTO 생성
                GradingInitializationRequest request = examGradingMapper.toGradingRequest(exam);

                // 2-2. 채점 서비스 API 호출
                gradingServiceClient.initializeGrading(request);

                // 2-3. 시험에 채점 초기화 완료 표시
                exam.markGradingInitialized();
                examRepository.save(exam);

                log.info("시험 채점 초기화 완료: examId={}, examTitle={}",
                        exam.getId(), exam.getExamTitle());
            } catch (Exception e) {
                log.error("시험 채점 초기화 실패: examId={}, error={}",
                        exam.getId(), e.getMessage(), e);
                // 실패해도 다음 시험 계속 처리
            }
        }
    }


}
