package com.dumva.submissionevaluation.domain.entity.mongo;

import com.dumva.submissionevaluation.domain.TestType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "submission_data")
public class SubmissionData {
    @Id
    private String id;

    private Long userId;
    private Long problemId;

    private TestType testType;

    private List<CodeReviewComment> codeReviewComments;

    private List<IntentComment> intentComments;

    private List<SubmittedFile> files;

    private String language;

    private String entryPoint;

    @CreatedDate
    private LocalDateTime createdAt;
}