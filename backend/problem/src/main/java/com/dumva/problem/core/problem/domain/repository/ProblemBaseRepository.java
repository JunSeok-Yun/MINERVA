package com.dumva.problem.core.problem.domain.repository;

import com.dumva.problem.core.problem.domain.entity.ProblemBase;
import com.dumva.problem.global.constant.ProblemType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProblemBaseRepository extends JpaRepository<ProblemBase, Long> {
    Optional<ProblemBase> findByProblemId(Long problemId);
    List<ProblemBase> findByProblemType(ProblemType problemType);

    @Query("SELECT COALESCE(MAX(p.problemNo), 0) FROM ProblemBase p")
    Long getMaxProblemNo();
}
