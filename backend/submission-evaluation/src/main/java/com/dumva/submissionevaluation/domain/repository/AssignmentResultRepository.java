package com.dumva.submissionevaluation.domain.repository;

import com.dumva.submissionevaluation.domain.entity.AssignmentResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssignmentResultRepository extends JpaRepository<AssignmentResult,Long> {
    @Query("""
        SELECT ar
        FROM AssignmentResult ar
        JOIN FETCH ar.submission s
        WHERE s.problemId = :problemId
          AND s.userId = :userId
        ORDER BY s.createdAt DESC
    """)
    List<AssignmentResult> findAllWithSubmissionByProblemAndUser(
            @Param("problemId") Long problemId,
            @Param("userId") Long userId
    );

    @Query("""
        SELECT COUNT(ar)
        FROM AssignmentResult ar
        JOIN ar.submission s
        WHERE s.problemId = :problemId
          AND s.userId = :userId
    """)
    int countByProblemIdAndUserId(
            @Param("problemId") Long problemId,
            @Param("userId") Long userId
    );


    @Query("""
        SELECT ar
        FROM AssignmentResult ar
        JOIN FETCH ar.submission s
        WHERE s.problemId = :problemId
          AND s.evaluationResult = com.dumva.submissionevaluation.domain.entity.Submission.EvaluationResult.PASS
          AND (:userNicknamePattern IS NULL OR s.userNickname LIKE :userNicknamePattern)
        ORDER BY s.createdAt DESC
    """)
    List<AssignmentResult> findPassedByProblemAndUser(
            @Param("problemId") Long problemId,
            @Param("userNicknamePattern") String userNicknamePattern
    );

    Optional<AssignmentResult> findBySubmission_Id(Long submissionId);
}
