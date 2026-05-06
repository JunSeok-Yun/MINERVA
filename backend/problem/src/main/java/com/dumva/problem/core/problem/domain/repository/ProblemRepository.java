package com.dumva.problem.core.problem.domain.repository;

import com.dumva.problem.core.problem.domain.entity.Problem;
import com.dumva.problem.core.problem.domain.repository.projection.MyProblemProjection;
import com.dumva.problem.core.problem.domain.repository.projection.ProblemListProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProblemRepository extends JpaRepository<Problem, Long> {

    Optional<Problem> findByProblemIdAndIsCurrentVersion(Long problemId, Boolean isCurrentVersion);

    @Query("""
                  SELECT pt.problemId, t.tagName
                  FROM ProblemTag pt
                  JOIN Tag t ON pt.tagId = t.id
                  WHERE pt.problemId IN :problemIds
            """)
    List<Object[]> findTagsByProblemIds(List<Long> problemIds);

    @Query("""
          select new com.dumva.problem.core.problem.domain.repository.projection.ProblemListProjection(
              pb.problemId,
              pb.problemNo,
              pb.problemType,
              p.title,
              p.description,
              null,
              ipc.language,
              p.status,
              p.createdAt
          )
          from ProblemBase pb
              join Problem p
                  on pb.problemId = p.problemId
                 and p.isCurrentVersion = true
              join IntentProblemCode ipc
                  on ipc.problemId = pb.problemId
                 and ipc.version = p.version
          where pb.problemType = com.dumva.problem.global.constant.ProblemType.INTENT
            and p.status = com.dumva.problem.global.constant.Status.APPROVED
          order by pb.problemId desc
          """)
    Page<ProblemListProjection> findIntentProblemsByPage(
        @Param("search") String search,
        Pageable pageable);

    @Query("""
          select new com.dumva.problem.core.problem.domain.repository.projection.ProblemListProjection(
              pb.problemId,
              pb.problemNo,
              pb.problemType,
              p.title,
              p.description,
              null,
              crp.language,
              p.status,
              p.createdAt
          )
          from ProblemBase pb
              join Problem p
                  on pb.problemId = p.problemId
                 and p.isCurrentVersion = true
              join CodeReviewProblem crp
                  on crp.problemId = p.problemId
                 and crp.version = p.version
          where pb.problemType = com.dumva.problem.global.constant.ProblemType.CODE_REVIEW
              and p.status = com.dumva.problem.global.constant.Status.APPROVED
          order by pb.problemId desc
          """)
    Page<ProblemListProjection> findCodeReviewProblemsByPage(
        @Param("search") String search,
        Pageable pageable);

    @Query("""
          SELECT DISTINCT new com.dumva.problem.core.problem.domain.repository.projection.ProblemListProjection(
              pb.problemId,
              pb.problemNo,
              pb.problemType,
              p.title,
              p.description,
              null,
              apc.language,
              p.status,
              p.createdAt
          )
          FROM ProblemBase pb
             JOIN Problem p ON pb.problemId = p.problemId
               AND p.isCurrentVersion = true
             JOIN AssignmentProblemCode apc ON apc.problemId = pb.problemId
               AND apc.version = p.version
          WHERE pb.problemType = com.dumva.problem.global.constant.ProblemType.ASSIGNMENT
            AND p.status = com.dumva.problem.global.constant.Status.APPROVED
          ORDER BY pb.problemId DESC
          """)
    Page<ProblemListProjection> findAssignmentProblemsByPage(
            @Param("search") String search,
            Pageable pageable);

    @Query("""
            SELECT DISTINCT new com.dumva.problem.core.problem.domain.repository.projection.ProblemListProjection(
                pb.problemId,
                pb.problemNo,
                pb.problemType,
                p.title,
                p.description,
                null,
                dpc.language,
                p.status,
                p.createdAt
            )
            FROM ProblemBase pb
                JOIN Problem p ON pb.problemId = p.problemId
                  AND p.isCurrentVersion = true
                JOIN DebuggingProblemCode dpc ON dpc.problemId = pb.problemId
                  AND dpc.version = p.version
            WHERE pb.problemType = com.dumva.problem.global.constant.ProblemType.DEBUGGING
                AND p.status = com.dumva.problem.global.constant.Status.APPROVED
            ORDER BY pb.problemId DESC
        """)
    Page<ProblemListProjection> findDebuggingProblemsByPage(
            @Param("search") String search,
            Pageable pageable);


    @Query("""
            SELECT  new com.dumva.problem.core.problem.domain.repository.projection.MyProblemProjection(
           pb.problemId,
           pb.problemNo,
           pb.problemType,
           pb.problemMode,
           p.title,
           p.status,
           p.createdAt
       )
       FROM ProblemBase pb
            JOIN Problem p ON pb.problemId = p.problemId 
                AND p.isCurrentVersion = true
       WHERE pb.authorUserEmail = :authorEmail
       ORDER BY pb.problemId DESC
       """)
    Page<MyProblemProjection> findMyProblems(
            @Param("authorEmail") String authorEmail,
            Pageable pageable);
}
