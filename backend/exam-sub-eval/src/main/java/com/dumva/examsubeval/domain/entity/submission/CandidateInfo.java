package com.dumva.examsubeval.domain.entity.submission;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 비정규화된 응시자 정보
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Embeddable
public class CandidateInfo {

    @Column(name = "candidate_id", nullable = false)
    private Long candidateId;

    @Column(name = "candidate_name", nullable = false)
    private String candidateName;

    @Column(name = "candidate_email", nullable = false)
    private String candidateEmail;

    public CandidateInfo(Long candidateId, String candidateName, String candidateEmail) {
        this.candidateId = candidateId;
        this.candidateName = candidateName;
        this.candidateEmail = candidateEmail;
    }
}
