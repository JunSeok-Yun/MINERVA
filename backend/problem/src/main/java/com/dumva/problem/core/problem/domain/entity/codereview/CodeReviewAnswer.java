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
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "code_review_answers", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"problem_id", "answer_number", "version"})
})
public class CodeReviewAnswer extends BaseTimeEntity {

    @Id @Tsid
    private Long id;

    @Column(name = "problem_id", nullable = false)
    private Long problemId;

    @Column(name = "answer_number", nullable = false)
    private Integer answerNumber;

    @Column(name = "answer", nullable = false, columnDefinition = "TEXT")
    private String answer;

    @Column(name = "start_line", nullable = false)
    private Integer startLine;

    @Column(name = "end_line", nullable = false)
    private Integer endLine;

    @Column(name = "is_core", nullable = false)
    private Boolean isCore;

    @Column(name = "version", nullable = false)
    private Integer version;
}