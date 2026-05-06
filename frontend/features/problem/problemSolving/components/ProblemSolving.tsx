"use client";

import type { ProblemType } from "../../types/problemTypes";
import { DebuggingSolving } from "./debugging/DebuggingSolving";
import { AssignmentSolving } from "./assignment/AssignmentSolving";
import { WeaknessSolving } from "./weakness/WeaknessSolving";
import { IntentSolving } from "./intent/IntentSolving";
import { useIsExamMode, useExamId } from "@/features/candidate/exam/utils/examMode";
import { useExam } from "@/features/candidate/exam/hooks/useExam";
import { convertProblemTypeserverToClient } from "@/lib/convertProblemType";
import type {
  ExamDebuggingDetail,
  ExamAssignmentDetail,
  ExamWeaknessDetail,
  ExamIntentDetail,
} from "@/features/candidate/exam/api/examProblemApiTypes";

interface ProblemSolvingProps {
  problemType: ProblemType;
  problemId: string;
}

/**
 * ProblemSolving 라우터
 *
 * Practice mode: Solving 컴포넌트가 자체적으로 API 호출
 * Exam mode: AuthStore에서 examId 가져오기 → useExam으로 캐싱된 데이터 가져오기 → Solving에 전달
 */
export function ProblemSolving({
  problemType,
  problemId,
}: ProblemSolvingProps) {
  // ========================================
  // Exam mode 체크 및 데이터 가져오기
  // ========================================
  const isExamMode = useIsExamMode();
  const examId = useExamId();

  // Exam mode일 때만 useExam 호출 (캐싱된 데이터 반환)
  const { data: examData } = useExam(examId!, {
    enabled: isExamMode && !!examId,
  });

  // 🐛 디버깅 로그
  console.log('🔍 ProblemSolving Debug:', {
    isExamMode,
    examId,
    problemId,
    problemType,
    examData,
    problems: examData?.problems,
  });

  // 현재 문제 찾기 (서버 타입을 클라이언트 타입으로 변환)
  const currentExamProblem = examData?.problems.find(
    p => {
      const convertedType = convertProblemTypeserverToClient(p.problemType);
      console.log('🔍 Comparing problem:', {
        problemId: p.problemId,
        targetProblemId: problemId,
        match: p.problemId === problemId,
        serverType: p.problemType,
        convertedType,
        targetType: problemType,
        typeMatch: convertedType === problemType,
      });
      return p.problemId === problemId;  // 일단 타입 체크 제거하고 ID만 비교
    }
  );

  console.log('🔍 Found currentExamProblem:', currentExamProblem);

  // ========================================
  // 타입별 라우팅 (examData 전달)
  // ========================================

  // 디버깅 테스트
  if (problemType === "debugging") {
    return <DebuggingSolving problemId={problemId} examData={currentExamProblem as ExamDebuggingDetail | undefined} />;
  }

  // 과제 테스트
  if (problemType === "assignment") {
    return <AssignmentSolving problemId={problemId} examData={currentExamProblem as ExamAssignmentDetail | undefined} />;
  }

  // 취약점 테스트
  if (problemType === "review-weakness") {
    return <WeaknessSolving problemId={problemId} examData={currentExamProblem as ExamWeaknessDetail | undefined} />;
  }

  // 의도테스트
  if (problemType === "review-intent") {
    return <IntentSolving problemId={problemId} examData={currentExamProblem as ExamIntentDetail | undefined} />;
  }

  // 임시: 다른 타입은 아직 구현 안 됨
  return <div>지원하지 않는 문제 타입입니다: {problemType}</div>;
}
