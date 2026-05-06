import { Test, QuestionType, ExamStatus } from "../../types/evaluateTypes";

export const test3: Test = {
  id: "3",
  name: "2025 백엔드 개발자 채용 시험",
  startTime: "2025-11-20 10:00:00",
  endTime: "2025-11-20 12:00:00",
  candidates: 0,
  completionRate: 0,
  examStatus: ExamStatus.CREATED,
  questions: [
    {
      id: 1,
      title: "1. API 보안 취약점을 찾아 리뷰를 작성하시오.",
      type: QuestionType.CODE_REVIEW,
      solutionReviews: [{} as any, {} as any, {} as any],
    },
    {
      id: 2,
      title: "2. 데이터베이스 인덱스 설계에 대해 설명하시오.",
      type: QuestionType.INTENT,
      solutionReviews: [{} as any, {} as any, {} as any, {} as any],
    },
    {
      id: 3,
      title: "3. RESTful API를 설계하시오.",
      type: QuestionType.ASSIGNMENT,
      solutionReviews: [{} as any],
    },
  ],
  candidateList: [],
};
