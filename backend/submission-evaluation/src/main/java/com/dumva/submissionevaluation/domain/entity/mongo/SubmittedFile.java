package com.dumva.submissionevaluation.domain.entity.mongo;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@NoArgsConstructor
public class SubmittedFile {
    private String path;
    private String content;

    public static SubmittedFile of(String path, String content) {
        SubmittedFile submittedFile = new SubmittedFile();
        submittedFile.path = path;
        submittedFile.content = content;
        return submittedFile;
    }
}