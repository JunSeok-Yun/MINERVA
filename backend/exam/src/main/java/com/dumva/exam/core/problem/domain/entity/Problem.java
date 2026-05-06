package com.dumva.exam.core.problem.domain.entity;

import com.dumva.common.entity.BaseTimeEntity;
import io.hypersistence.utils.hibernate.id.Tsid;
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
@Table(name = "problems", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"problem_id", "version"})
})
public class Problem extends BaseTimeEntity {

    @Id @Tsid
    private Long id;

    @Column(name = "problem_id")
    private Long problemId;

    @Column(name = "version", nullable = false)
    private Integer version;

    @Column(name = "is_current_version", nullable = false)
    private Boolean isCurrentVersion;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    public static Problem from(Long problemId, String title, String description) {
        return Problem.builder()
                .problemId(problemId)
                .version(1)
                .isCurrentVersion(true)
                .title(title)
                .description(description)
                .build();
    }
}
