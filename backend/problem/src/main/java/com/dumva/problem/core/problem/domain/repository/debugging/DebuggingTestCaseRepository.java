package com.dumva.problem.core.problem.domain.repository.debugging;

import com.dumva.problem.core.problem.domain.entity.debugging.DebuggingTestCase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DebuggingTestCaseRepository extends JpaRepository<DebuggingTestCase, Long> {

    @Query("""
            SELECT dtc
            FROM DebuggingTestCase dtc
            WHERE dtc.problemId = :problemId
                AND dtc.version = :version
            ORDER BY dtc.testCaseNumber ASC
            """)
    List<DebuggingTestCase> findByProblemIdAndVersion(Long problemId, Integer version);
}
