package com.dumva.submissionevaluation.domain.repository;

import com.dumva.submissionevaluation.domain.entity.Submission;
import com.dumva.submissionevaluation.domain.repository.dto.ProblemStatisticsDto;
import com.dumva.submissionevaluation.domain.repository.dto.UserProblemStatusDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    // SubmissionData 검색을 위한 mongoDB의 id 가져오기.
    @Query("SELECT s.submissionDataId FROM Submission s WHERE s.id = :submissionId")
    String findSubmissionDataIdBySubmissionId(@Param("submissionId") Long submissionId);

    // 특정 문제의 특정 사용자 제출 내역 조회
    List<Submission> findByProblemIdAndUserIdOrderByCreatedAtDesc(Long problemId, Long userId);

    // 특정 문제의 전체 제출 내역 조회
    List<Submission> findByProblemId(Long problemId);

    // 특정 사용자가 특정 문제에 제출한 적이 있는지 확인
    boolean existsByProblemIdAndUserId(Long problemId, Long userId);

    // 특정 사용자가 특정 문제를 PASS한 적이 있는지 확인
    boolean existsByProblemIdAndUserIdAndEvaluationResult(Long problemId, Long userId, Submission.EvaluationResult evaluationResult);

    // 여러 문제의 제출 통계를 일괄 조회
    @Query("SELECT new com.dumva.submissionevaluation.domain.repository.dto.ProblemStatisticsDto(" +
            "s.problemId, " +
            "CAST(COUNT(s) AS int), " +
            "CAST(COALESCE(SUM(CASE WHEN s.evaluationResult = :pass THEN 1 ELSE 0 END), 0) AS int)) " +
            "FROM Submission s " +
            "WHERE s.problemId IN :problemIds " +
            "GROUP BY s.problemId")
    List<ProblemStatisticsDto> findStatisticsByProblemIds(@Param("problemIds") List<Long> problemIds,
                                                          @Param("pass") Submission.EvaluationResult pass);

    // 여러 문제 중 특정 사용자가 제출한 적이 있는 문제 ID 목록 조회
    @Query("SELECT DISTINCT s.problemId FROM Submission s " +
            "WHERE s.problemId IN :problemIds " +
            "AND s.userId = :userId")
    List<Long> findSubmittedProblemIds(@Param("problemIds") List<Long> problemIds,
                                       @Param("userId") Long userId);

    // 여러 문제에 대한 사용자의 제출 상태 조회
    @Query("SELECT new com.dumva.submissionevaluation.domain.repository.dto.UserProblemStatusDto(" +
            "s.problemId, " +
            "SUM(CASE WHEN s.evaluationResult = :pass THEN 1 ELSE 0 END)) " +
            "FROM Submission s " +
            "WHERE s.problemId IN :problemIds " +
            "AND s.userId = :userId " +
            "GROUP BY s.problemId")
    List<UserProblemStatusDto> findUserProblemStatus(@Param("problemIds") List<Long> problemIds,
                                                     @Param("userId") Long userId,
                                                     @Param("pass") Submission.EvaluationResult pass);

    // 특정 문제의 PASS된 제출 조회 (userId가 null이면 모든 사용자, 아니면 특정 사용자)
    // TODO: String 검색 성능 고려 필요함
    @Query("""
        SELECT s FROM Submission s
        WHERE s.problemId = :problemId
          AND s.evaluationResult = :pass
          AND (:userNicknamePattern IS NULL OR s.userNickname LIKE :userNicknamePattern)
        ORDER BY s.createdAt DESC
       """)
    List<Submission> findPassedSubmissions(@Param("problemId") Long problemId,
                                          @Param("pass") Submission.EvaluationResult pass,
                                          @Param("userNicknamePattern") String userNicknamePattern);

    // 가장 큰 submission_no 조회 (Redis 장애 시 폴백용)
    @Query("SELECT COALESCE(MAX(s.submissionNo), 0) FROM Submission s")
    Long getMaxSubmissionNo();

    // 특정 사용자가 PASS한 모든 문제 조회
    List<Submission> findByUserIdAndEvaluationResultOrderByCreatedAtDesc(Long userId, Submission.EvaluationResult evaluationResult);

    List<Submission> findAllByProblemIdAndUserId(Long problemId, Long userId);

}