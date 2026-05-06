package com.dumva.exam.core.problem.domain.repository;

import com.dumva.exam.core.problem.domain.entity.Problem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProblemRepository extends JpaRepository<Problem, Long> {
    Optional<Problem> findByProblemIdAndIsCurrentVersion(Long problemId, Boolean isCurrentVersion);
}
