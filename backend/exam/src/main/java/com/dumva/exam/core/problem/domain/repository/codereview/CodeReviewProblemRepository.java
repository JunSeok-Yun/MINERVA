package com.dumva.exam.core.problem.domain.repository.codereview;

import com.dumva.exam.core.problem.domain.entity.codereview.CodeReviewProblem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CodeReviewProblemRepository extends JpaRepository<CodeReviewProblem, Long> {

    Optional<CodeReviewProblem> findByProblemIdAndVersion(Long problemId, Integer version);
}
