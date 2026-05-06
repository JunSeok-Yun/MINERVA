package com.dumva.exam.core.exam.domain.repository.exam;

import com.dumva.exam.core.exam.domain.entity.exam.ExamProblem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExamProblemRepository extends JpaRepository<ExamProblem, Long> {

    List<ExamProblem> findByExamId(Long examId);
    /**
     * 시험 ID와 문제 ID로 ExamProblem 조회
     */
    Optional<ExamProblem> findByExamIdAndProblemId(Long examId, Long problemId);

    /**
     * 시험 ID로 모든 문제 조회 (문제 번호 오름차순)
     */
    List<ExamProblem> findByExamIdOrderByProblemNoAsc(Long examId);

    /**
     * 시험 ID로 모든 문제 매핑 삭제
     */
    void deleteByExamId(Long examId);
}
