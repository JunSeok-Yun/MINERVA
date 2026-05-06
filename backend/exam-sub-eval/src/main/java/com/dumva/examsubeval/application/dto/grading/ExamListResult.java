package com.dumva.examsubeval.application.dto.grading;

import com.dumva.examsubeval.domain.GradingStatus;
import com.dumva.examsubeval.domain.entity.mongo.ExamSnapshot;
import com.dumva.examsubeval.domain.entity.submission.CandidateExamResult;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ExamListResult {
    private List<ExamSummary> exams;

    public static ExamListResult of(
            List<ExamSnapshot> allSnapshots,
            List<CandidateExamResult> allExamResults
    ) {
        ExamListResult result = new ExamListResult();

        // examId별로 스냅샷 그룹핑 (각 시험당 첫 번째 스냅샷만 사용 - 시험 메타데이터는 동일)
        Map<Long, ExamSnapshot> examSnapshotMap = allSnapshots.stream()
                .collect(Collectors.toMap(
                        ExamSnapshot::getExamId,
                        snapshot -> snapshot,
                        (existing, replacement) -> existing
                ));

        result.exams = examSnapshotMap.values().stream()
                .map(snapshot -> {
                    List<CandidateExamResult> examResults = allExamResults.stream()
                            .filter(r -> r.getExamId().equals(snapshot.getExamId()))
                            .toList();
                    return ExamSummary.from(snapshot, examResults);
                })
                .toList();
        return result;
    }

    @Getter
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static class ExamSummary {
        private Long examId;
        private String examName;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private Integer totalCandidates;
        private Integer gradedCandidates;
        private String examStatus;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public static ExamSummary from(ExamSnapshot snapshot, List<CandidateExamResult> examResults) {
            ExamSummary summary = new ExamSummary();
            summary.examId = snapshot.getExamId();
            summary.examName = snapshot.getExamTitle();
            summary.startTime = snapshot.getExamStartTime();
            summary.endTime = snapshot.getExamEndTime();
            summary.totalCandidates = examResults.size();
            summary.gradedCandidates = (int) examResults.stream()
                    .filter(r -> r.getGradingStatus() == GradingStatus.GRADED)
                    .count();
            summary.examStatus = calculateExamStatus(
                    snapshot.getExamStartTime(),
                    snapshot.getExamEndTime(),
                    examResults
            );
            summary.createdAt = snapshot.getCreatedAt();
            summary.updatedAt = snapshot.getUpdatedAt();
            return summary;
        }

        private static String calculateExamStatus(
                LocalDateTime startTime,
                LocalDateTime endTime,
                List<CandidateExamResult> examResults
        ) {
            LocalDateTime now = LocalDateTime.now();

            // 시험 예정
            if (now.isBefore(startTime)) {
                return "SCHEDULED";
            }

            // 시험 진행중
            if (now.isBefore(endTime)) {
                return "IN_PROGRESS";
            }

            // 시험 종료 후: 채점 중 또는 완료
            if (examResults.isEmpty()) {
                return "COMPLETED";
            }

            long totalCandidates = examResults.size();
            long gradedCandidates = examResults.stream()
                    .filter(r -> r.getGradingStatus() == GradingStatus.GRADED)
                    .count();

            // 모든 응시자 채점 완료
            if (gradedCandidates == totalCandidates) {
                return "COMPLETED";
            }

            // 채점 중
            return "GRADING";
        }
    }
}
