package com.dumva.exam.core.exam.domain.repository.exam;

import com.dumva.exam.core.exam.domain.entity.exam.ExamDraft;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ExamDraftRepository extends JpaRepository<ExamDraft, Long> {

    Optional<ExamDraft> findByAuthorUserId(Long authorUserId);

    void deleteByAuthorUserId(Long authorUserId);

    boolean existsByAuthorUserId(Long authorUserId);

}
