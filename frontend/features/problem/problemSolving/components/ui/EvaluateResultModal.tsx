  "use client";

  import { X, Check, XCircle } from "lucide-react";
  import { motion, AnimatePresence } from "framer-motion";
  import { Button } from "@/components/ui/button";
  import { Checkbox } from "@/components/ui/CheckBox";
  import { usePathname } from "next/navigation";
  import type {
    EvaluateUnionResponse,
    EvaluateDebuggingTestCaseSSE,
    EvaluateDebuggingCompleteSSE,
  } from "../../api/ProblemSolvingApiTypes";
  import type { ProblemType } from "@/features/problem/types/problemTypes";

  interface EvaluateResultModalProps {
    isOpen: boolean;
    onClose: () => void;
    result: EvaluateDebuggingCompleteSSE | EvaluateUnionResponse | null; // 평가 결과 정보
    streamingCases?: EvaluateDebuggingTestCaseSSE[]; // 실시간 스트리밍 케이스 (디버깅 전용)
    problemType: ProblemType;
    isHintVisible?: boolean; // 취약점 테스트일때, 힌트 체크박스 상태
    onHintVisibleChange?: (visible: boolean) => void;
    isPending: boolean; // 로딩 상태
  }

  export function EvaluateResultModal({
    isOpen,
    onClose,
    result,
    streamingCases = [],
    problemType,
    isHintVisible,
    onHintVisibleChange,
    isPending,
  }: EvaluateResultModalProps) {
    // isPending일 때는 result 없이도 모달 표시
    if (!isOpen) return null;

    const pathname = usePathname();
    const isExam = pathname.includes("/exam");
    const isPassed = result?.passed;

    // 시험모드 결과 텍스트 결정
    const getResultText = () => {
      if (!isExam) {
        // 연습 모드: 기존대로 PASS/FAIL
        return isPassed ? "PASS" : "FAIL";
      }

      // 시험 모드:
      // 의도/리뷰 테스트는 무조건 ACCEPT
      if (problemType === "review-intent" || problemType === "review-weakness") {
        return "ACCEPT";
      }

      // 디버깅/과제 테스트: PASS면 ACCEPT, FAIL이면 FAIL
      return isPassed ? "ACCEPT" : "FAIL";
    };

    // 문제 타입별 추가 정보 렌더링
    const renderAdditionalInfo = () => {
      switch (problemType) {
        // 디버깅 테스트 평가 결과 (SSE)
        case "debugging":
          if (result) {
            // errorMessage가 있으면 컴파일/런타임 에러
            if ("errorMessage" in result && result.errorMessage) {
              return (
                <div className="bg-gray-100 border border-gray-300 rounded-lg p-4 mt-4">
                  <p className="text-sm text-gray-800 whitespace-pre-wrap break-words">
                    {result.errorMessage}
                  </p>
                </div>
              );
            }

            // 정상적인 테스트 결과
            if ("testTotalCount" in result && "totalExecutionTimeMs" in result) {
              return (
                <div className="space-y-4">
                  {/* 테스트 케이스 통과 현황 */}
                  <div className="text-center space-y-1">
                    <p className="text-sm text-gray-500">테스트 케이스</p>
                    <p className="text-2xl font-semibold">
                      {result.testPassedCount} / {result.testTotalCount}
                    </p>
                  </div>

                  {/* 총 실행 시간 & 메모리 */}
                  <div className="grid grid-cols-2 gap-4 text-center">
                    <div>
                      <p className="text-xs text-gray-500">총 실행시간</p>
                      <p className="text-lg font-medium">{result.totalExecutionTimeMs}ms</p>
                    </div>
                    <div>
                      <p className="text-xs text-gray-500">총 메모리</p>
                      <p className="text-lg font-medium">{result.totalMemoryUsedMb}MB</p>
                    </div>
                  </div>

                  {/* 각 테스트 케이스 결과 */}
                  <div className="max-h-60 overflow-y-auto space-y-2 mt-4">
                    {result.testCases?.map((testCase, index) => (
                      <div
                        key={index}
                        className={`p-3 rounded border ${
                          testCase.passed
                            ? "bg-green-50 border-green-200"
                            : "bg-red-50 border-red-200"
                        }`}
                      >
                        <div className="flex items-center justify-between mb-2">
                          <div className="flex items-center gap-2">
                            {testCase.passed ? (
                              <Check className="w-4 h-4 text-green-600" />
                            ) : (
                              <XCircle className="w-4 h-4 text-red-600" />
                            )}
                            <span className="font-medium text-sm">
                              테스트 케이스 #{index + 1}
                            </span>
                          </div>
                          <span className="text-xs text-gray-500">
                            {testCase.executionTimeMs}ms / {testCase.memoryUsedMb}MB
                          </span>
                        </div>
                        {!testCase.hidden && (
                          <div className="text-xs space-y-1 text-gray-600">
                            <div>입력: {testCase.io.input}</div>
                            <div>출력: {testCase.io.output}</div>
                            <div>기대값: {testCase.io.expected}</div>
                          </div>
                        )}
                      </div>
                    ))}
                  </div>
                </div>
              );
            }
          }
          return null;

        // 과제 테스트 평가 결과
        case "assignment":
          if (result && "testTotalCount" in result) {
            return (
              <div className="space-y-1 text-center">
                {/* 맞은 테케 / 전체 테케 */}
                <div className="text-lg">
                  <p>테스트 케이스</p>
                  {result.testPassedCount} / {result.testTotalCount}
                </div>
              </div>
            );
          }
          return null;

        // 취약점 테스트 평가 결과
        case "review-weakness":
          // 타입 추론을 위한 if문
          if (result && "coreCount" in result) {
            return (
              <>
                {/* PASS면 바로 다 보여주기, FAIL이면 checkBox 체크 되있을때만 힌트 보여주기. */}
                {(result.passed || isHintVisible) && (
                  <div className="space-y-1 text-center">
                    {/* 핵심 답안 개수 */}
                    <div className="text-lg">
                      핵심 답안: {result.coreCorrectCount} / {result.coreCount}
                    </div>
                    {/* 전체 답안 개수 */}
                    <div className="text-lg">
                      전체 답안: {result.totalCorrectCount} / {result.totalCount}
                    </div>
                  </div>
                )}
              </>
            );
          }
          return null;

        // 의도 테스트 평가 결과
        case "review-intent":
          // 타입 추론을 위한 if문
          if (result && "totalCorrectCount" in result)
            return (
              <>
                {result.passed && (
                  <div>
                    평가 결과: {result.totalCorrectCount} / {result.totalCount}
                  </div>
                )}
              </>
            );

        default:
          return null;
      }
    };

    return (
      <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50">
        <div className="relative bg-white rounded-lg shadow-xl w-full max-w-md p-8">
          <AnimatePresence mode="wait">
            {/* 로딩 중 (디버깅은 실시간 진행 상황 표시) */}
            {isPending && (
              <motion.div
                key="grading"
                initial={{ opacity: 0, scale: 0.95 }}
                animate={{ opacity: 1, scale: 1 }}
                exit={{ opacity: 0, scale: 0.95 }}
                transition={{ duration: 0.3 }}
                className="flex flex-col items-center justify-center py-12"
              >
                <p className="text-3xl font-extrabold">채점 중...</p>
                {/* 부엉이 동영상 */}
                <video autoPlay loop muted className="w-64 h-64 mb-4">
                  <source src="/evaluating.mp4" type="video/mp4" />
                </video>
                <p className="text-lg text-gray-600 mb-4">채점에 1분정도 소요될 수 있습니다</p>

                {/* 디버깅: 실시간 진행 상황 표시 */}
                {problemType === "debugging" && streamingCases.length > 0 && (
                  <div className="w-full max-h-40 overflow-y-auto space-y-2 mt-4">
                    {streamingCases.map((testCase, index) => (
                      <motion.div
                        key={index}
                        initial={{ opacity: 0, x: -20 }}
                        animate={{ opacity: 1, x: 0 }}
                        className={`p-2 rounded text-sm ${
                          testCase.passed
                            ? "bg-green-100 text-green-800"
                            : "bg-red-100 text-red-800"
                        }`}
                      >
                        <div className="flex items-center gap-2">
                          {testCase.passed ? (
                            <Check className="w-4 h-4" />
                          ) : (
                            <XCircle className="w-4 h-4" />
                          )}
                          <span>
                            테스트 #{index + 1} - {testCase.executionTimeMs}ms /{" "}
                            {testCase.memoryUsedMb}MB
                          </span>
                        </div>
                      </motion.div>
                    ))}
                  </div>
                )}
              </motion.div>
            )}

            {/* 결과 표시 */}
            {!isPending && result && (
              <motion.div
                key="result"
                initial={{ opacity: 0, scale: 0.95 }}
                animate={{ opacity: 1, scale: 1 }}
                exit={{ opacity: 0, scale: 0.95 }}
                transition={{ duration: 0.3 }}
              >
                {/* X 닫기 버튼 */}
                <Button
                  onClick={onClose}
                  variant="ghost"
                  size="icon"
                  className="absolute top-4 right-4 text-gray-400 hover:text-gray-600"
                >
                  <X className="w-5 h-5" />
                </Button>

                {/* 평가 결과 */}
                <div className="text-center mb-8">
                  {/* PASS, FAIL, ACCEPT */}
                  <h2 className="text-5xl font-bold mb-6">
                    {getResultText()}
                  </h2>

                  {/* 취약점이면 힌트 보기 체크박스 */}
                  {problemType === "review-weakness" &&
                  isHintVisible !== undefined &&
                  onHintVisibleChange ? (
                    <div className="flex justify-center mb-6">
                      <Checkbox
                        checked={isHintVisible}
                        onChange={onHintVisibleChange}
                        label="힌트 보기"
                      />
                    </div>
                  ) : (
                    <></>
                  )}

                  {/* 추가 정보 */}
                  {renderAdditionalInfo()}
                </div>

                {/* 확인 버튼 */}
                <Button
                  onClick={onClose}
                  className="w-full bg-purple-600 hover:bg-purple-700 text-white py-6 text-base"
                >
                  확인
                </Button>
              </motion.div>
            )}
          </AnimatePresence>
        </div>
      </div>
    );
  }