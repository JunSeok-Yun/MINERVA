package com.dumva.problem.core.problem.domain.entity.debugging;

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
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "debugging_problem_code", uniqueConstraints = {
        @UniqueConstraint(name = "uk_debugging_problem_file",
                columnNames = {"problem_id", "version", "project_type", "file_path"})
})
public class DebuggingProblemCode extends BaseTimeEntity {

    @Id @Tsid
    private Long id;

    @Column(name = "problem_id", nullable = false)
    private Long problemId;

    @Column(name = "version", nullable = false)
    private Integer version;

    @Column(name = "project_type", nullable = false, length = 50)
    private String projectType;

    @Column(name = "file_path", nullable = false, length = 500)
    private String filePath;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "language")
    private String language;

    public static DebuggingProblemCode of(
            Long problemId,
            Integer version,
            String projectType,
            String filePath,
            String content,
            String language
    ) {
        return DebuggingProblemCode.builder()
                .problemId(problemId)
                .version(version)
                .projectType(projectType)
                .filePath(filePath)
                .content(content)
                .language(language)
                .build();
    }
}
