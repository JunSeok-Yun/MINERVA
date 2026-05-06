package com.dumva.problem.core.problem.domain.entity.codereview;

import com.dumva.common.entity.BaseTimeEntity;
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
@Table(name = "code_review_problem", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"problem_id", "version"})
})
public class CodeReviewProblem extends BaseTimeEntity {

    @Id @Tsid
    private Long id;

    @Column(name = "problem_id", nullable = false)
    private Long problemId;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "language", nullable = false)
    private String language;

    @Column(name = "correct_count", nullable = false)
    private Integer correctCount;

    @Column(name = "version", nullable = false)
    private Integer version;
}
