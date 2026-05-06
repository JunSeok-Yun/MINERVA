package com.dumva.examsubeval.domain.repository;

import com.dumva.examsubeval.domain.entity.submission.CandidateExamResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CandidateExamResultRepository extends JpaRepository<CandidateExamResult, Long> {

    Optional<CandidateExamResult> findByExamIdAndCandidateInfo_CandidateId(Long examId, Long candidateId);

    List<CandidateExamResult> findByExamId(Long examId);
}
