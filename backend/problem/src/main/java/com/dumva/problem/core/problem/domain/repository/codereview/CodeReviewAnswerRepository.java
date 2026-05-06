package com.dumva.problem.core.problem.domain.repository.codereview;

import com.dumva.problem.core.problem.domain.entity.codereview.CodeReviewAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CodeReviewAnswerRepository extends JpaRepository<CodeReviewAnswer, Long> {

    List<CodeReviewAnswer> findByProblemIdOrderByAnswerNumberAsc(Long problemId);
    List<CodeReviewAnswer> findByProblemIdAndVersionOrderByAnswerNumberAsc(Long problemId, Integer version);
}
