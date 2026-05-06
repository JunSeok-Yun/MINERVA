package com.dumva.examsubeval.domain.repository;

import com.dumva.examsubeval.domain.entity.submission.ProblemGrading;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProblemGradingRepository extends JpaRepository<ProblemGrading, Long> {

    List<ProblemGrading> findByExamIdAndCandidateInfo_CandidateId(Long examId, Long candidateId);

    List<ProblemGrading> findByExamId(Long examId);

    List<ProblemGrading> findByExamIdAndProblemId(Long examId, Long problemId);
}
