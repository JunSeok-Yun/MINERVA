package com.dumva.exam.core.exam.domain.entity.exam;

import com.dumva.common.entity.BaseTimeEntity;
import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Type;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "exam_drafts")
public class ExamDraft extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "author_user_id", nullable = false, unique = true)
    private Long authorUserId;

    @Column(name = "author_user_name")
    private String authorUserName;

    @Column(name = "author_user_email")
    private String authorUserEmail;

    @Type(JsonBinaryType.class)
    @Column(name = "draft_data", nullable = false, columnDefinition = "jsonb")
    private String draftData;

    public void updateDraft(String draftData) {
        this.draftData = draftData;
    }
}
