package com.dumva.examsubeval.domain.entity.mongo;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SubmittedFile {
    private String content;
    private String path;

    public static SubmittedFile of(String content, String path) {
        SubmittedFile file = new SubmittedFile();
        file.content = content;
        file.path = path;
        return file;
    }
}
