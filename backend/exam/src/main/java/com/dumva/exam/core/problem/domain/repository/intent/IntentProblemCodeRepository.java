package com.dumva.exam.core.problem.domain.repository.intent;

import com.dumva.exam.core.problem.domain.entity.intetnt.IntentProblemCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IntentProblemCodeRepository extends JpaRepository<IntentProblemCode, Long> {

    Optional<IntentProblemCode> findByProblemIdAndVersion(Long problemId, Integer version);
}
