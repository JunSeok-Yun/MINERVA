import type { ProblemType } from "../types/problemTypes";
import type { RestrictedArea } from "../components/codeEditor";
import type {
  GetProblemDetailResponse,
  IntentQuestion,
} from "../problemDetail/api/DetailDescription/DetailDescriptionApiTypes";
import { EditorVariant } from "../components/codeEditor";
import { UserComment } from "../problemSolving/api/ProblemSolvingApiTypes";
import { Review } from "../components/codeEditor";

// 문제 타입별 variant 결정하는 유틸 함수
export function determineVariant(problemType: ProblemType): EditorVariant {
  const variantMap: Record<ProblemType, EditorVariant> = {
    debugging: "debugging",
    assignment: "assignment",
    "review-weakness": "review-weakness",
    "review-intent": "review-intent",
  };

  return variantMap[problemType];
}

// 서버 응답에서 CodeEditor용 RestrictedArea 추출
export function extractRestrictedAreas(
  problemType: ProblemType,
  problemData: GetProblemDetailResponse
): RestrictedArea[] | undefined {
  // review-intent만 제한 모드
  if (problemType === "review-intent" && "highlights" in problemData) {
    return problemData.highlights.map((highlight) => ({
      id: String(highlight.questionNumber), // questionNumber를 id로 사용
      startLine: highlight.startLine,
      endLine: highlight.endLine,
    }));
  }

  // 나머지 타입은 제한 없음 (자유 모드)
  return undefined;
}

// CodeEditor의 Review[]를 API 제출용 UserComment[]로 변환
export function reviewsToUserComments(
  reviews: Review[],
  highlights: IntentQuestion[]
): UserComment[] {
  // saved 상태만 필터링
  const savedReviews = reviews.filter((review) => review.status === "saved");

  return savedReviews.map((review, index) => {
    let questionNumber: number;

    if (highlights && highlights.length > 0) {
      // 의도 테스트: highlights에서 questionNumber 찾기
      const highlight = highlights.find(
        (h) => h.startLine === review.startLine && h.endLine === review.endLine
      );

      if (!highlight) {
        // 이론적으로 발생하지 않아야 하지만 방어 코드
        console.warn(
          `[Error] ${review.startLine}-${review.endLine} ` +
            `하이라이팅 존재하지 않음`
        );
        questionNumber = index + 1; 
      } else {
        questionNumber = highlight.questionNumber;
      }
    } else {
      // 취약점 테스트: 리뷰 순서대로 1, 2, 3...
      questionNumber = index + 1; 
    }

    return {
      questionNumber,
      comment: review.content,
    };
  });
}