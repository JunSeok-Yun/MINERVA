package com.dumva.exam.core.problem.domain.entity;

import com.dumva.common.entity.BaseTimeEntity;
import com.dumva.exam.global.constant.ProblemType;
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
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "problem_id")
    private Long problemId;

    @Column(name = "problem_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private ProblemType problemType;

    @Column(name = "author_user_id", nullable = false)
    private Long authorUserId;

    @Column(name = "author_user_name")
    private String authorUserName;

    @Column(name = "author_user_email")
    private String authorUserEmail;

    // TODO: 도메인에서 DTO 의존성 제거
    public static ProblemBase from(ProblemType problemType, Long authorId, String authorName, String authorEmail) {
        return ProblemBase.builder()
                .problemType(problemType)
                .authorUserId(authorId)
                .authorUserName(authorName)
                .authorUserEmail(authorEmail)
                .build();
    }
}
