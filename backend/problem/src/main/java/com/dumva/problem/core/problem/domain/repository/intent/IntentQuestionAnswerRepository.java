package com.dumva.problem.core.problem.domain.repository.intent;

import com.dumva.problem.core.problem.domain.entity.intent.IntentQuestionAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IntentQuestionAnswerRepository extends JpaRepository<IntentQuestionAnswer, Long> {

    List<IntentQuestionAnswer> findByProblemIdOrderByQuestionNumberAsc(Long problemId);
    List<IntentQuestionAnswer> findByProblemIdAndVersionOrderByQuestionNumberAsc(Long problemId, Integer version);
}
