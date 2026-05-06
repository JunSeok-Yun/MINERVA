package com.dumva.exam.core.exam.domain.repository.exam;

import com.dumva.exam.core.exam.domain.entity.exam.Exam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ExamRepository extends JpaRepository<Exam, Long> {

    /**
     * active API용: SCHEDULED + IN_PROGRESS 조회
     * - 정식 등록됨 (isDraft = false)
     * - 시험 확정됨 (isConfirmed = true)
     * - 아직 종료 안 됨 (endTime > now)
     */
    @Query("""
          SELECT e
          FROM Exam e
          WHERE e.isDraft = false
            AND e.isConfirmed = true
            AND e.endTime > :now
          ORDER BY e.startTime ASC
      """)
    List<Exam> findActiveExams(@Param("now") LocalDateTime now);

    /**
     * prepared API용: CREATED + PREPARING 조회
     * - 정식 등록됨 (isDraft = false)
     * - 시험 미확정 (isConfirmed = false)
     */
    @Query("""
          SELECT e
          FROM Exam e
          WHERE e.isDraft = false
            AND e.isConfirmed = false
          ORDER BY e.createdAt DESC
      """)
    List<Exam> findPreparedExams();

    /**
     * 특정 사용자의 모든 시험 조회
     */
    List<Exam> findByAuthorUserIdOrderByCreatedAtDesc(Long authorUserId);

    /**
     * 종료되었지만 채점 초기화가 안된 시험 조회
     */
    @Query("SELECT e FROM Exam e WHERE e.endTime < :now AND e.isGradingInitialized = false AND e.isDraft =false")
    List<Exam> findEndedExamsNotInitialized(@Param("now") LocalDateTime now);

}
