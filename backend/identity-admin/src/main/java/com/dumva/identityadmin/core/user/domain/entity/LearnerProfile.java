package com.dumva.identityadmin.core.user.domain.entity;

import io.hypersistence.utils.hibernate.id.Tsid;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "learner_profile")
public class LearnerProfile {

    @Id @Tsid
    private Long userId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private Users user;

    @Column(nullable = false, unique = true)
    private String email;

    public static LearnerProfile create(Users user, String email) {
        LearnerProfile learnerProfile = new LearnerProfile();
        learnerProfile.user = user;
        learnerProfile.email = email;
        return learnerProfile;
    }
}
