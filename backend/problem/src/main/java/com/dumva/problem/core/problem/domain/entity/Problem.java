package com.dumva.problem.core.problem.domain.entity;

import com.dumva.common.entity.BaseTimeEntity;
import com.dumva.problem.core.problem.application.dto.ProblemBaseInfo;
import com.dumva.problem.global.constant.Status;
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

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private Status status;

    public static Problem from(Long problemId, ProblemBaseInfo baseInfo) {
        return Problem.builder()
                .problemId(problemId)
                .version(1)
                .isCurrentVersion(true)
                .title(baseInfo.title())
                .description(baseInfo.description())
                .status(baseInfo.status())
                .build();
    }
}
