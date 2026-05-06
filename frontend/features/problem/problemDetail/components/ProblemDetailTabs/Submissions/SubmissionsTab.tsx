import { ProblemType } from "@/features/problem/types/problemTypes";
import { WeaknessSubmissions } from "./WeaknessSubmissions";
import { IntentSubmissions } from "./IntentSubmissions";
import { AssignmentSubmissions } from "./AssignmentSubmissions";
import { DebuggingSubmissions } from "./DebuggingSubmissions";

interface SubmissionsTabProps {
  submissionType: "mine" | "others";
  problemType: ProblemType;
  problemId: string;
}

// 나의 제출기록, 다른 사람의 제출기록 모두 거의 유사한 컴포넌트이므로 하나의 파일에서 사용.
export function SubmissionsTab({
  submissionType,
  problemType,
  problemId,
}: SubmissionsTabProps) {
  // 문제 타입별 나의 제출기록 컴포넌트 렌더링

  switch (problemType) {
    case "debugging": {
      return (
        <DebuggingSubmissions
          problemType="debugging"
          problemId={problemId}
          submissionType={submissionType}
        />
      );
    }

    case "assignment": {
      return (
        <AssignmentSubmissions
          problemType="assignment"
          problemId={problemId}
          submissionType={submissionType}
        />
      );
    }

    case "review-weakness": {
      return (
        <WeaknessSubmissions
          problemType="review-weakness"
          problemId={problemId}
          submissionType={submissionType}
        />
      );
    }

    case "review-intent": {
      return (
        <IntentSubmissions
          problemType="review-intent"
          problemId={problemId}
          submissionType={submissionType}
        />
      );
    }
    default:
      return null;
  }
}
