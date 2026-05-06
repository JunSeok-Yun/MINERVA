package com.dumva.exam.core.problem.domain.repository;

import com.dumva.exam.core.problem.domain.entity.ProblemBase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProblemBaseRepository extends JpaRepository<ProblemBase, Long> {

    Optional<ProblemBase> findByProblemId(Long problemId);
}
