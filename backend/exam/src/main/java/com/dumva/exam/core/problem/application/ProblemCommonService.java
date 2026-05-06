package com.dumva.exam.core.problem.application;

import com.dumva.exam.core.problem.domain.entity.Problem;
import com.dumva.exam.core.problem.domain.entity.ProblemBase;
import com.dumva.exam.core.problem.domain.repository.ProblemBaseRepository;
import com.dumva.exam.core.problem.domain.repository.ProblemRepository;
import com.dumva.exam.global.constant.ProblemType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProblemCommonService {

    private final ProblemBaseRepository problemBaseRepository;
    private final ProblemRepository problemRepository;
    /**
     * filePath를 분석하여 PROBLEM 또는 SOLUTION을 결정
     * "solution", "answer" 키워드가 경로에 포함되어 있으면
     SOLUTION, 그 외는 PROBLEM
     */
    public String checkProjectType(String filePath) {
        if (filePath == null) {
            return "PROBLEM";
        }

        String lowerPath = filePath.toLowerCase();

        if (lowerPath.contains("solution") ||
                lowerPath.contains("answer")) {
            return "SOLUTION";
        }

        return "PROBLEM";
    }

    @Transactional
    public Long saveProblemBase(
            ProblemType problemType,
            String title,
            String description,
            Long authorId,
            String authorName,
            String authorEmail
    ) {

        ProblemBase problemBase = ProblemBase.from(problemType, authorId, authorName, authorEmail);
        problemBaseRepository.save(problemBase);

        Problem problem = Problem.builder()
                .problemId(problemBase.getProblemId())
                .version(1)
                .isCurrentVersion(true)
                .title(title)
                .description(description)
                .build();
        problemRepository.save(problem);

        return problemBase.getProblemId();
    }

    public String exchangeFilePath(String filePath) {
        return filePath
                .replaceFirst("^debugging/(problem|solution|answer)/", "")
                .replaceFirst("^assignment/(problem|solution|answer)/", "");
    }
}
