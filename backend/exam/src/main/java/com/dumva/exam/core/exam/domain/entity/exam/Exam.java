package com.dumva.exam.core.exam.domain.entity.exam;

import com.dumva.common.entity.BaseTimeEntity;
import io.hypersistence.utils.hibernate.id.Tsid;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "exams")
public class Exam extends BaseTimeEntity {

    @Id
    @Tsid
    private Long id;

    @Column(name = "exam_title", nullable = false)
    private String examTitle;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Column(name = "author_user_id", nullable = false)
    private Long authorUserId;

    @Column(name = "author_user_name")
    private String authorUserName;

    @Column(name = "author_user_email")
    private String authorUserEmail;

    @Column(name = "is_draft")
    @Builder.Default
    private Boolean isDraft = false;

    @Column(name = "is_confirmed")
    @Builder.Default
    private Boolean isConfirmed = false;

    @Column(name = "is_grading_initialized")
    @Builder.Default
    private Boolean isGradingInitialized = false;

    public void markGradingInitialized() {
        this.isGradingInitialized = true;
    }

    public void confirm() {
        this.isConfirmed = true;
    }

    public void publish(){
        this.isDraft = false;
    }

    /**
     * 시험 정보 업데이트
     */
    public void updateExamInfo(String examTitle, LocalDateTime
            startTime, LocalDateTime endTime) {
        this.examTitle = examTitle;
        this.startTime = startTime;
        this.endTime = endTime;
    }

}