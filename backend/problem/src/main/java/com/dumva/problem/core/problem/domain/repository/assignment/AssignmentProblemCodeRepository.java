package com.dumva.problem.core.problem.domain.repository.assignment;

import com.dumva.problem.core.problem.domain.entity.assignment.AssignmentProblemCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssignmentProblemCodeRepository extends JpaRepository<AssignmentProblemCode, Long> {

    @Query("""
            SELECT apc
            FROM AssignmentProblemCode apc
            WHERE apc.problemId = :problemId
                AND apc.version = :version
                AND apc.projectType = 'PROBLEM'
            ORDER BY apc.filePath ASC
            """)
    List<AssignmentProblemCode> findProblemFilesByProblemIdAndVersion(Long problemId, Integer version);

    /**
     * Solution 프로젝트 파일만 조회 (현재 버전)
     */
    @Query("""
          SELECT apc
          FROM AssignmentProblemCode apc
          WHERE apc.problemId = :problemId
          AND apc.version = :version
          AND apc.projectType = 'SOLUTION'
          ORDER BY apc.filePath
      """)
    List<AssignmentProblemCode> findSolutionFilesByProblemIdAndVersion(Long problemId, Integer version);

}
