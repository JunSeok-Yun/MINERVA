package com.dumva.problem.core.problem.domain.repository.intent;

import com.dumva.problem.core.problem.domain.entity.intent.IntentProblemCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IntentProblemCodeRepository extends JpaRepository<IntentProblemCode, Long> {

    Optional<IntentProblemCode> findByProblemIdAndVersion(Long problemId, Integer version);
}
