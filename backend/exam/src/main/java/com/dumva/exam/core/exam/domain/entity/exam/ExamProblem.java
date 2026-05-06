package com.dumva.exam.core.exam.domain.entity.exam;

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
@Table(name = "exam_problems", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"exam_id", "problem_id"})})
public class ExamProblem extends BaseTimeEntity {

    @Id
    @Tsid
    private Long id;

    @Column(name = "exam_id", nullable = false)
    private Long examId;

    @Column(name = "problem_id", nullable = false)
    private Long problemId;

    @Column(name = "problem_no", nullable = false)  // 추가
    private Integer problemNo;
}
