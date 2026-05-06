package com.dumva.identityadmin.core.user.domain.repository;

import com.dumva.identityadmin.core.user.domain.dto.CandidateUserDto;
import com.dumva.identityadmin.core.user.domain.dto.CompanyUserDto;
import com.dumva.identityadmin.core.user.domain.dto.ExamCandidateDto;
import com.dumva.identityadmin.core.user.domain.entity.Users;
import com.dumva.identityadmin.core.user.domain.dto.UserDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<Users, Long> {

    @Query("""
    SELECT new com.dumva.identityadmin.core.user.domain.dto.UserDto(
        u.id,
        l.email,
        u.name,
        u.role
    )
    FROM LearnerProfile l
    JOIN l.user u
    WHERE l.email = :email
    """)
    Optional<UserDto> findUserDtoByEmail(String email);

    @Query("""
        SELECT new com.dumva.identityadmin.core.user.domain.dto.CompanyUserDto(
            u.id,
            c.email,
            u.name,
            u.role,
            u.password
        )
        FROM CompanyProfile c
        JOIN c.user u
        WHERE c.email = :email
    """)
    Optional<CompanyUserDto> findCompanyUserDtoByEmail(String email);

    @Query("""
        SELECT new com.dumva.identityadmin.core.user.domain.dto.CandidateUserDto(
            u.id,
            c.email,
            u.name,
            u.role,
            u.password,
            c.examId
        )
        FROM CandidateProfile c
        JOIN c.user u
        WHERE c.candidateNo = :candidateNo
    """)
    Optional<CandidateUserDto> findCandidateUserDtoByCandidateNo(String candidateNo);

    @Query("""
         SELECT new com.dumva.identityadmin.core.user.domain.dto.ExamCandidateDto(
             u.name,
             c.email
         )
         FROM CandidateProfile c
         JOIN c.user u
         WHERE c.examId = :examId
     """)
    List<ExamCandidateDto> findExamCandidates(Long examId);

    @Query("""
        SELECT u.id
        FROM CandidateProfile c
        JOIN c.user u
        WHERE c.examId = :examId
        AND c.email = :email
    """)
    Optional<Long> findCandidateIdByEmailAndExamId(String email, Long examId);
}
