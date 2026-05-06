package com.dumva.submissionevaluation.infrastructure.gms;

import com.dumva.common.exception.DumvaException;
import com.dumva.submissionevaluation.application.dto.codereview.CodeReviewItemResult;
import com.dumva.submissionevaluation.application.dto.codereview.CodeReviewSolutionCommand.CodeReviewSolution;
import com.dumva.submissionevaluation.application.dto.codereview.UserCodeReviewCommand;
import com.dumva.submissionevaluation.global.ErrorCode;
import com.dumva.submissionevaluation.infrastructure.gms.dto.CodeReviewLLMRequest;
import com.dumva.submissionevaluation.infrastructure.gms.dto.CodeReviewLLMResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Component
@Slf4j
@RequiredArgsConstructor
public class CodeReviewEvaluator {
    private final GMSClient gmsClient;

    public CompletableFuture<List<CodeReviewItemResult>> evaluate(
            List<CodeReviewSolution> codeReviewSolutions,
            List<UserCodeReviewCommand> userCodeReviewCommands) {

        CodeReviewLLMRequest request = buildLLMRequest(codeReviewSolutions, userCodeReviewCommands);
        String prompt = generatePrompt(request);

        return gmsClient.callLLM(prompt, CodeReviewLLMResponse.class)
                .thenApply(llmResponse -> llmResponse.evaluations().stream()
                        .map(eval -> {
                            Integer matchedAnswerStartLine = null;
                            Integer matchedAnswerEndLine = null;
                            boolean isCore = false;

                            if (eval.matchedAnswerIndex() != null) {
                                if (eval.matchedAnswerIndex() < 0 || eval.matchedAnswerIndex() >= codeReviewSolutions.size()) {
                                    log.error("{} is out of bounds for the correct comment range", eval.matchedAnswerIndex());
                                    throw new DumvaException(ErrorCode.GMS_INVALID_RESPONSE);
                                }

                                CodeReviewSolution codeReviewSolution = codeReviewSolutions.get(eval.matchedAnswerIndex());
                                matchedAnswerStartLine = codeReviewSolution.startLine();
                                matchedAnswerEndLine = codeReviewSolution.endLine();
                                isCore = codeReviewSolution.isCore();
                            }

                            if (eval.userCommentIndex() < 0 || eval.userCommentIndex() >= userCodeReviewCommands.size()) {
                                log.error("{} is out of bounds for user comments", eval.userCommentIndex());
                                throw new DumvaException(ErrorCode.GMS_INVALID_RESPONSE);
                            }

                            UserCodeReviewCommand userCodeReviewCommand = userCodeReviewCommands.get(eval.userCommentIndex());

                            return CodeReviewItemResult.of(
                                    userCodeReviewCommand.startLine(),
                                    userCodeReviewCommand.endLine(),
                                    matchedAnswerStartLine,
                                    matchedAnswerEndLine,
                                    eval.isCorrect(),
                                    isCore,
                                    eval.llmComment()
                            );
                        })
                        .toList());
    }

    /**
     * LLM에게 요청할 질문 형식 만들기
     */
    private CodeReviewLLMRequest buildLLMRequest(
            List<CodeReviewSolution> codeReviewSolutions,
            List<UserCodeReviewCommand> userCodeReviewCommands
    ) {
        List<String> answerCommentTexts = codeReviewSolutions.stream()
                .map(c -> String.format("[%d] %s", c.questionNumber(), c.comment()))
                .toList();

        List<String> userCommentTexts = userCodeReviewCommands.stream()
                .map(u -> String.format("[%d] %s", u.questionNumber(), u.comment()))
                .toList();

        return CodeReviewLLMRequest.of(answerCommentTexts, userCommentTexts);
    }

    private String generatePrompt(CodeReviewLLMRequest request) {
        return """
                역할: 코드 품질 평가 전문가
                
                임무: 사용자가 작성한 코드 리뷰 코멘트를 정답과 비교하여 채점하시오.
                
                중요 사항:
                - 의미적으로 동일한 내용을 설명하면 정답으로 인정하시오.
                - 표현이 다르더라도 핵심 개념이 같으면 매칭하시오.
                
                매칭 규칙 (중요!):
                - 각 정답은 최대 한 번만 사용할 수 있습니다.
                - 이미 매칭된 정답은 다른 사용자 코멘트와 다시 매칭할 수 없습니다.
                - 사용자 코멘트를 순서대로 평가하며, 먼저 매칭된 정답은 이후 평가에서 제외됩니다.
                - 매칭 가능한 정답이 없으면 isCorrect: false로 처리합니다.
                
                입력:
                사용자 제출 코멘트:
                %s
                
                정답 리스트:
                %s
                
                출력 형식:
                {
                    "evaluations": [
                        {
                            "userCommentIndex": 0,
                            "matchedAnswerIndex": 0,
                            "isCorrect": true,
                            "llmComment": "구체적인 평가 이유"
                        }
                    ]
                }
                
                채점 기준:
                1. 의미적으로 동일한 내용이면 정답으로 인정
                2. 표현이 다르더라도 핵심 개념이 같으면 매칭
                
                채점 과정 예시:
                1. 사용자 코멘트 0 평가 → 정답 0과 매칭 (정답 0 사용됨)
                2. 사용자 코멘트 1 평가 → 정답 0과 유사하지만 이미 사용됨 → 다른 정답과 매칭되는게 없으면 isCorrect: false
                3. 사용자 코멘트 2 평가 → 정답 1과 매칭 (정답 1 사용됨)
                
                주의:
                - 모든 학생 코멘트에 대해 평가를 생성하시오.
                - 긍정편향에 주의하시오.
                - 동일한 matchedAnswerIndex가 여러 번 나타나면 안 됩니다.
                - 매칭되는 정답이 없으면 isCorrect: false, matchedAnswerIndex: null로 설정하시오.
                - llmComment는 반드시 한국어로 작성하시오.
                """.formatted(
                formatCommentsWithIndex(request.userComments()),
                formatCommentsWithIndex(request.answerComments())
        );
    }

    private String formatCommentsWithIndex(List<String> comments) {
        if (comments == null || comments.isEmpty()) {
            return "(없음)";
        }

        StringBuilder sb = new StringBuilder();
        for (String comment : comments) {
            sb.append(comment).append(System.lineSeparator());
        }
        return sb.toString();
    }

}
