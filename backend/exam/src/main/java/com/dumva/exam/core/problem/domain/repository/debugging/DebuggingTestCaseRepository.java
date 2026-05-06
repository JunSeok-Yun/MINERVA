package com.dumva.exam.core.problem.domain.repository.debugging;

import com.dumva.exam.core.problem.domain.entity.debugging.DebuggingTestCase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DebuggingTestCaseRepository extends JpaRepository<DebuggingTestCase, Long> {

    List<DebuggingTestCase> findByProblemIdAndVersionOrderByTestCaseNumber(Long problemId, Integer version);
    List<DebuggingTestCase> findByProblemIdAndVersionAndIsHiddenFalse(Long problemId, Integer version);

}
