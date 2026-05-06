package com.dumva.exam.core.problem.domain.repository.intent;

import com.dumva.exam.core.problem.domain.entity.intetnt.IntentQuestionAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IntentQuestionAnswerRepository extends JpaRepository<IntentQuestionAnswer, Long> {

    List<IntentQuestionAnswer> findByProblemIdAndVersionOrderByQuestionNumber(Long problemId, Integer version);
}
