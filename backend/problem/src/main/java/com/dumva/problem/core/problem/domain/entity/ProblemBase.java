package com.dumva.problem.core.problem.domain.entity;

import com.dumva.common.entity.BaseTimeEntity;
import com.dumva.problem.core.problem.application.dto.ProblemBaseInfo;
import com.dumva.problem.global.constant.Mode;
import com.dumva.problem.global.constant.ProblemType;
import io.hypersistence.utils.hibernate.id.Tsid;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "problem_base")
public class ProblemBase extends BaseTimeEntity {

    @Id @Tsid
    @Column(name = "problem_id")
    private Long problemId;

    @Column(name = "problem_no", unique = true, nullable = false)
    private Long problemNo;

    @Column(name = "problem_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private ProblemType problemType;

    @Column(name = "problem_mode", nullable = false)
    @Enumerated(EnumType.STRING)
    private Mode problemMode;

    @Column(name = "author_user_id", nullable = false)
    private Long authorUserId;

    @Column(name = "author_user_name")
    private String authorUserName;

    @Column(name = "author_user_email")
    private String authorUserEmail;

    // TODO: 도메인에서 DTO 의존성 제거
    public static ProblemBase from(Long problemNo, ProblemType problemType, ProblemBaseInfo baseInfo, Long authorId, String authorName, String authorEmail) {
        return ProblemBase.builder()
                .problemNo(problemNo)
                .problemType(problemType)
                .problemMode(baseInfo.problemMode())
                .authorUserId(authorId)
                .authorUserName(authorName)
                .authorUserEmail(authorEmail)
                .build();
    }
}
