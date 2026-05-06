package com.dumva.submissionevaluation.infrastructure.gms;

import com.dumva.submissionevaluation.application.dto.intent.IntentItemResult;
import com.dumva.submissionevaluation.application.dto.intent.UserIntentCommand;
import com.dumva.submissionevaluation.infrastructure.gms.dto.IntentLLMRequest;
import com.dumva.submissionevaluation.infrastructure.gms.dto.IntentLLMResponse;
import com.dumva.submissionevaluation.application.dto.intent.IntentSolutionCommand.IntentSolution;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Component
@Slf4j
@RequiredArgsConstructor
public class IntentEvaluator {
    private final GMSClient gmsClient;

    public CompletableFuture<List<IntentItemResult>> evaluate(
            List<IntentSolution> intentSolutions,
            List<UserIntentCommand> userIntentCommands
    ) {
        IntentLLMRequest request = buildLLMRequest(intentSolutions, userIntentCommands);
        String prompt = generatePrompt(request);

        log.info("=== Code Review Intent Evaluation ===");

        return gmsClient.callLLM(prompt, IntentLLMResponse.class)
                .thenApply(llmResponse -> llmResponse.evaluations().stream()
                        .map(eval -> IntentItemResult.of(
                                eval.questionNumber(),
                                eval.isCorrect(),
                                eval.llmComment()
                        ))
                        .toList());
    }

    private String generatePrompt(IntentLLMRequest request) {
        StringBuilder questionsText = new StringBuilder();
        for (IntentLLMRequest.QuestionAnswer qa : request.questions()) {
            questionsText.append(String.format("""
                    [질문 %d]
                    모범 답안: %s
                    사용자 답변: %s
                    
                    """, qa.questionNumber(), qa.correctAnswer(), qa.userAnswer()));
        }

        return """
                역할: 코드 의도 파악 평가 전문가
                
                임무: 사용자가 작성한 코드 의도 설명을 모범 답안과 비교하여 채점하시오.
                
                중요 사항:
                - 의미적으로 동일한 내용을 설명하면 정답으로 인정하시오.
                - 표현이 다르더라도 핵심 개념과 의도가 같으면 정답으로 인정하시오.
                - 부분적으로 맞거나 불완전한 답변은 오답으로 처리하시오.
                
                입력:
                %s
                
                출력 형식:
                {
                    "evaluations": [
                        {
                            "questionNumber": 1,
                            "isCorrect": true,
                            "llmComment": "구체적인 평가 이유"
                        }
                    ]
                }
                
                채점 기준:
                1. 의미적으로 동일한 내용이면 정답으로 인정
                2. 표현이 다르더라도 핵심 의도가 같으면 정답
                3. 부분적으로만 맞으면 오답 처리
                4. 모호하거나 불명확한 답변은 오답 처리
                
                주의:
                - 모든 질문에 대해 평가를 생성하시오.
                - 긍정편향에 주의하시오.
                - llmComment는 반드시 한국어로 작성하시오.
                - 왜 정답/오답인지 간략히 설명하시오.
                """.formatted(questionsText.toString());
    }

    /**
     * LLM 요청 빌드
     */
    private IntentLLMRequest buildLLMRequest(
            List<IntentSolution> intentSolutions,
            List<UserIntentCommand> userIntentCommands
    ) {
        List<IntentLLMRequest.QuestionAnswer> questions = intentSolutions.stream()
                .map(answer -> {
                    UserIntentCommand userCommand = userIntentCommands.stream()
                            .filter(user -> user.questionNumber() == answer.questionNumber())
                            .findFirst()
                            .orElse(null);

                    String userAnswer = userCommand != null ? userCommand.comment() : "";

                    return IntentLLMRequest.QuestionAnswer.of(
                            answer.questionNumber(),
                            answer.answer(),
                            userAnswer
                    );
                })
                .toList();

        return IntentLLMRequest.of(questions);
    }
}