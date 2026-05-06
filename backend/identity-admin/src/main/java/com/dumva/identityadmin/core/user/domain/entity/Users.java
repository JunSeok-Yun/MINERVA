package com.dumva.identityadmin.core.user.domain.entity;

import com.dumva.common.entity.BaseTimeEntity;
import io.hypersistence.utils.hibernate.id.Tsid;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "users")
public class Users extends BaseTimeEntity {

    @Id @Tsid
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = true)
    private String password;

    private String nickname;

    @Column(unique = true)
    private String token;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    public enum Role {
        LEARNER,
        COMPANY,
        CANDIDATE,
        ADMIN
    }

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private LearnerProfile learnerProfile;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private CompanyProfile companyProfile;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private CandidateProfile candidateProfile;

    public static Users createLearnerOf(String email, String name) {
        Users user =  new Users();
        user.nickname = email;
        user.name = name;
        user.role = Role.LEARNER;
        user.learnerProfile = LearnerProfile.create(user, email);
        return user;
    }

    public static Users createCompanyOf(String email, String password, String businessNumber, String companyName){
        Users user = new Users();
        user.companyProfile = CompanyProfile.create(user, email, companyName, businessNumber);
        user.password = password;
        user.name = companyName;
        user.role = Role.COMPANY;
        return user;
    }

    public static Users createCandidateOf(String email, String name, String candidateNo, Long examId){
        Users user = new Users();
        user.candidateProfile = CandidateProfile.create(user, email, candidateNo, examId);
        user.name = name;
        user.role = Role.CANDIDATE;

        return user;
    }

    public void updatePassword(String encodedPassword){
        this.password = encodedPassword;
    }
}
