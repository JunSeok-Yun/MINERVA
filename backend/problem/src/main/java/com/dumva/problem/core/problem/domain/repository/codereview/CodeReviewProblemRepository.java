package com.dumva.problem.core.problem.domain.repository.codereview;

import com.dumva.problem.core.problem.domain.entity.codereview.CodeReviewProblem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CodeReviewProblemRepository extends JpaRepository<CodeReviewProblem, Long> {

    Optional<CodeReviewProblem> findByProblemId(Long problemId);
    Optional<CodeReviewProblem> findByProblemIdAndVersion(Long problemId, Integer version);
}
