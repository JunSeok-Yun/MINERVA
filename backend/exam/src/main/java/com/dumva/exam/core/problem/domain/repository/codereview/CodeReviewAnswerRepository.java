package com.dumva.exam.core.problem.domain.repository.codereview;

import com.dumva.exam.core.problem.domain.entity.codereview.CodeReviewAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CodeReviewAnswerRepository extends JpaRepository<CodeReviewAnswer, Long> {

    List<CodeReviewAnswer> findByProblemIdAndVersionOrderByAnswerNumber(Long problemId, Integer version);
}
