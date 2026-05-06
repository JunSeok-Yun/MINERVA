package com.dumva.problem.core.problem.domain.repository;

import com.dumva.problem.core.problem.domain.entity.ProblemTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProblemTagRepository extends JpaRepository<ProblemTag, Long> {

    @Query("""
      select t.tagName
      from ProblemTag pt
      join Tag t on pt.tagId = t.id
      where pt.problemId = :problemId
      order by t.tagName asc
      """)
    List<String> findTagNamesByProblemId(Long problemId);

}
