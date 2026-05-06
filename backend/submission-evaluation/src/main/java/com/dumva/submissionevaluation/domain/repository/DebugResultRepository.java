package com.dumva.submissionevaluation.domain.repository;

import com.dumva.submissionevaluation.domain.entity.DebugResult;
import com.dumva.submissionevaluation.domain.entity.Submission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DebugResultRepository extends JpaRepository<DebugResult, Long> {
    Optional<DebugResult> findBySubmission(Submission submission);

    Optional<DebugResult> findBySubmission_Id(Long submissionId);

    @Query("""
    SELECT dr FROM DebugResult dr
    JOIN dr.submission s
    WHERE s.problemId = :problemId
      AND s.evaluationResult = 'PASS'
      AND (:userNicknamePattern IS NULL OR s.userNickname LIKE :userNicknamePattern)
    ORDER BY s.createdAt DESC
""")
    List<DebugResult> findPassedByProblemAndUser(
            @Param("problemId") Long problemId,
            @Param("userNicknamePattern") String userNicknamePattern
    );

    @Query("""
        SELECT COUNT(dr)
        FROM DebugResult dr
        JOIN dr.submission s
        WHERE s.problemId = :problemId
          AND s.userId = :userId
    """)
    int countByProblemIdAndUserId(
            @Param("problemId") Long problemId,
            @Param("userId") Long userId
    );
}
