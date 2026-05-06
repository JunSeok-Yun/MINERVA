package com.dumva.exam.core.problem.domain.entity.assignment;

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
@Table(name = "assignment_problem_code", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"problem_id", "version", "project_type", "file_path"})})
public class AssignmentProblemCode extends BaseTimeEntity {

    @Id
    @Tsid
    private Long id;

    @Column(name = "problem_id", nullable = false)
    private Long problemId;

    @Column(name = "version", nullable = false)
    private Integer version;

    @Column(name = "project_type", nullable = false, length = 50)
    private String projectType;

    @Column(name = "file_path", nullable = false, length = 500)
    private String filePath;

    @Column(name = "content", nullable = false, columnDefinition =
            "TEXT")
    private String content;

    @Column(name = "language")
    private String language;
}
