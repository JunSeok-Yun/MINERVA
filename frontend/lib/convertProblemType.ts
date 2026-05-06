import { ProblemType } from "@/features/problem/types/problemTypes";

// 서버 타입 정의
type ServerProblemType = "DEBUGGING" | "ASSIGNMENT" | "CODE_REVIEW" | "INTENT";

// 양방향 매핑
const SERVER_TO_CLIENT: Record<ServerProblemType, ProblemType> = {
  "DEBUGGING": "debugging",
  "ASSIGNMENT": "assignment",
  "CODE_REVIEW": "review-weakness",
  "INTENT": "review-intent",
} as const;

const CLIENT_TO_SERVER: Record<ProblemType, ServerProblemType> = {
  "debugging": "DEBUGGING",
  "assignment": "ASSIGNMENT",
  "review-weakness": "CODE_REVIEW",
  "review-intent": "INTENT",
} as const;

// 서버 -> 클라이언트 변환
export function convertProblemTypeserverToClient(
  serverType: string
): ProblemType {
  return SERVER_TO_CLIENT[serverType as ServerProblemType] || serverType as ProblemType;
}

// 클라이언트 -> 서버 변환
export function convertProblemTypeclientToServer(
  clientType: ProblemType
): ServerProblemType {
  return CLIENT_TO_SERVER[clientType];
}

