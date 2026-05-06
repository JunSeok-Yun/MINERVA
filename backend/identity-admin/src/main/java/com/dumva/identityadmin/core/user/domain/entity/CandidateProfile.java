package com.dumva.identityadmin.core.user.domain.entity;

import io.hypersistence.utils.hibernate.id.Tsid;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(
        name = "candidate_profile",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"email", "exam_id"})
        }
)
public class CandidateProfile {

    @Id @Tsid
    private Long userId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private Users user;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private Long examId;

    @Column(nullable = false)
    private String candidateNo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    public enum Status {
        PENDING,
        SENT,
        FAIL
    }

    public CandidateProfile(Users user, String email ,String candidateNo, Long examId){
        this.user = user;
        this.email = email;
        this.candidateNo = candidateNo;
        this.examId = examId;
        this.status = Status.PENDING;
    }

    public void markEmailSent(){
        this.status = Status.SENT;
    }

    public void markEmailFailed(){
        this.status = Status.FAIL;
    }

    public static CandidateProfile create(Users user,String email, String candidateNo, Long examId){
        return new CandidateProfile(user, email, candidateNo, examId);
    }
}
