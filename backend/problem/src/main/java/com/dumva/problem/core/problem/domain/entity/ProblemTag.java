package com.dumva.problem.core.problem.domain.entity;

import com.dumva.common.entity.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(
        name = "problem_tags",
        uniqueConstraints = @UniqueConstraint(columnNames = {"problem_id", "tag_id"})
)
public class ProblemTag extends BaseTimeEntity {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "tag_id", nullable = false)
    private Long tagId;

    @Column(name = "problem_id", nullable = false)
    private Long problemId;
}
