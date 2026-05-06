package com.dumva.exam.core.problem.domain.repository.assignment;

import com.dumva.exam.core.problem.domain.entity.assignment.AssignmentProblemCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssignmentProblemCodeRepository extends JpaRepository<AssignmentProblemCode, Long> {

    List<AssignmentProblemCode> findByProblemIdAndVersion(Long problemId, Integer version);
}
