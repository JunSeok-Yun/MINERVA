package com.dumva.submissionevaluation.domain.repository;

import com.dumva.submissionevaluation.application.dto.codereview.CodeReviewSubResult;
import com.dumva.submissionevaluation.domain.entity.CodeReviewResult;
import com.dumva.submissionevaluation.domain.entity.Submission;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CodeReviewResultRepository extends JpaRepository<CodeReviewResult, Long> {
    Optional<CodeReviewResult> findBySubmission(Submission submission);

    @Query("""
        select new com.dumva.submissionevaluation.application.dto.codereview.CodeReviewSubResult(
            s.id,
            s.submissionNo,
            s.userNickname,
            r.coreFoundCount,
            r.answerFoundCount,
            case when s.evaluationResult = com.dumva.submissionevaluation.domain.entity.Submission.EvaluationResult.PASS then true else false end,
            s.createdAt
        )
        from Submission s
        join CodeReviewResult r on r.submission = s
        where s.problemId = :problemId
          and (cast(:userId as long) is null or s.userId = :userId)
          and (cast(:userNickname as string) is null or s.userNickname = :userNickname)
          and (:onlyPassed = false or s.evaluationResult = com.dumva.submissionevaluation.domain.entity.Submission.EvaluationResult.PASS)
          and (cast(:cursorSubmissionId as long) is null or s.id < :cursorSubmissionId)
        order by s.id desc
        """)
    List<CodeReviewSubResult> findDtoByProblemWithKeyset(
            @Param("problemId") Long problemId,
            @Param("userId") Long userId,
            @Param("userNickname") String userNickname,
            @Param("onlyPassed") boolean onlyPassed,
            @Param("cursorSubmissionId") Long cursorSubmissionId,
            Pageable pageable
    );

    @Query("""
        SELECT COUNT(cr)
        FROM CodeReviewResult cr
        JOIN cr.submission s
        WHERE s.problemId = :problemId
          AND s.userId = :userId
    """)
    int countByProblemIdAndUserId(
            @Param("problemId") Long problemId,
            @Param("userId") Long userId
    );

    CodeReviewResult findBySubmission_Id(Long submissionId);
}
