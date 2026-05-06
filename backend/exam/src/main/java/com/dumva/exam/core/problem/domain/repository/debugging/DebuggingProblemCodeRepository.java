package com.dumva.exam.core.problem.domain.repository.debugging;

import com.dumva.exam.core.problem.domain.entity.debugging.DebuggingProblemCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DebuggingProblemCodeRepository extends JpaRepository<DebuggingProblemCode, Long> {

    List<DebuggingProblemCode> findByProblemIdAndVersion(Long problemId, Integer version);
}
