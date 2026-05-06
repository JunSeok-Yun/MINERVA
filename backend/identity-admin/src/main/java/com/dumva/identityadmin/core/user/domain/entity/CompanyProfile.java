package com.dumva.identityadmin.core.user.domain.entity;

import io.hypersistence.utils.hibernate.id.Tsid;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "company_profile")
public class CompanyProfile {

    @Id @Tsid
    private Long userId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private Users user;

    @Column(nullable = false, unique = true)
    private String email;

    private String companyName;

    private String businessNumber;

    public CompanyProfile(Users user, String email, String companyName, String businessNumber){
        this.user = user;
        this.email = email;
        this.companyName = companyName;
        this.businessNumber = businessNumber;
    }

    public static CompanyProfile create(Users user, String email, String companyName, String businessNumber){
        return new CompanyProfile(user, email, companyName, businessNumber);
    }
}
