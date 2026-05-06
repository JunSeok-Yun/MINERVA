package com.dumva.identityadmin.core.user.domain.repository;

import com.dumva.identityadmin.core.user.domain.entity.CandidateProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CandidateProfileRepository extends JpaRepository<CandidateProfile, Long> {
    List<CandidateProfile> findAllByExamId(Long examId);
}
