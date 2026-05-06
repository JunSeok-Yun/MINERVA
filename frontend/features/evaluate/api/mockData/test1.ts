import { Test, QuestionType, ExamStatus } from "../../types/evaluateTypes";

export const test1: Test = {
  id: "test-1",
  name: "2025 신입 개발자 역량 평가",
  startTime: "2025-11-10 14:00:00",
  endTime: "2025-11-10 16:00:00",
  candidates: 58,
  completionRate: 100,
  examStatus: ExamStatus.COMPLETED,
  questions: [
    {
      id: 1,
      title: "1. JavaScript 클로저에 대해 설명하시오.",
      type: QuestionType.INTENT,
      solutionReviews: [{} as any, {} as any, {} as any, {} as any, {} as any], // 5개 질문
      statistics: {
        correctCount: 42,
        incorrectCount: 16,
        averageScore: 3.6,
        scoreDistribution: {
          labels: ["0-20", "21-40", "41-60", "61-80", "81-100"],
          data: [3, 5, 8, 22, 20],
        },
      },
    },
    {
      id: 2,
      title: "2. RESTful API의 원칙에 대해 설명하시오.",
      type: QuestionType.INTENT,
      solutionReviews: [{} as any, {} as any, {} as any, {} as any, {} as any], // 5개 질문
      statistics: {
        correctCount: 48,
        incorrectCount: 10,
        averageScore: 4.1,
        scoreDistribution: {
          labels: ["0-20", "21-40", "41-60", "61-80", "81-100"],
          data: [2, 2, 6, 18, 30],
        },
      },
    },
    {
      id: 3,
      title: "3. 다음 코드의 시간 복잡도를 구하시오.",
      type: QuestionType.CODE_REVIEW,
      solutionReviews: [{} as any, {} as any, {} as any, {} as any], // 4개 질문
      statistics: {
        correctCount: 35,
        incorrectCount: 23,
        averageScore: 2.6,
        scoreDistribution: {
          labels: ["0-20", "21-40", "41-60", "61-80", "81-100"],
          data: [5, 8, 12, 20, 13],
        },
      },
    },
    {
      id: 4,
      title: "4. CSS Box Model에 대해 설명하시오.",
      type: QuestionType.DEBUG,
      solutionReviews: [{} as any, {} as any, {} as any], // 3개 질문
      statistics: {
        correctCount: 52,
        incorrectCount: 6,
        averageScore: 2.7,
        scoreDistribution: {
          labels: ["0-20", "21-40", "41-60", "61-80", "81-100"],
          data: [1, 1, 4, 12, 40],
        },
      },
    },
  ],
  candidateList: [
    {
      id: "c1",
      name: "김민수",
      email: "minsu.kim@example.com",
      startedAt: "2025-11-10 14:05:20",
      submittedAt: "2025-11-10 15:45:30",
      status: "graded" as const,
      passed: true,
      correctAnswers: 3,
      totalQuestions: 4,
    },
    {
      id: "c2",
      name: "이지은",
      email: "jieun.lee@example.com",
      startedAt: "2025-11-10 14:02:15",
      submittedAt: "2025-11-10 15:50:12",
      status: "graded" as const,
      passed: true,
      correctAnswers: 4,
      totalQuestions: 4,
    },
    {
      id: "c3",
      name: "박준혁",
      email: "junhyuk.park@example.com",
      startedAt: "2025-11-10 14:10:35",
      submittedAt: "2025-11-10 15:52:48",
      status: "graded" as const,
      passed: true,
      correctAnswers: 3,
      totalQuestions: 4,
    },
    {
      id: "c4",
      name: "최서연",
      email: "seoyeon.choi@example.com",
      startedAt: "2025-11-10 14:08:10",
      submittedAt: "2025-11-10 15:55:22",
      status: "graded" as const,
      passed: true,
      correctAnswers: 3,
      totalQuestions: 4,
    },
    {
      id: "c5",
      name: "정우진",
      email: "woojin.jung@example.com",
      startedAt: "2025-11-10 14:01:05",
      submittedAt: "2025-11-10 15:58:05",
      status: "graded" as const,
      passed: true,
      correctAnswers: 4,
      totalQuestions: 4,
    },
  ],
};
