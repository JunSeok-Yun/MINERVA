package com.dumva.problem.core.problem.domain.repository.debugging;

import com.dumva.problem.core.problem.domain.entity.debugging.DebuggingProblemCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DebuggingProblemCodeRepository extends JpaRepository<DebuggingProblemCode, Long> {

    @Query("""
            SELECT dpc
            FROM DebuggingProblemCode dpc
            WHERE dpc.problemId = :problemId
                AND dpc.version = :version
                AND dpc.projectType = 'PROBLEM'
            ORDER BY dpc.filePath ASC
            """)
    List<DebuggingProblemCode> findProblemFilesByProblemIdAndVersion(Long problemId, Integer version);
}
