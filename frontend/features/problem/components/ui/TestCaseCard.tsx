"use client";

import { useState } from "react";
import { Card, CardContent } from "@/components/ui/card";
import { Copy, Check } from "lucide-react";
import { Button } from "@/components/ui/button";

interface TestCaseCardProps {
  testCaseNumber: number;
  inputData: string;
  outputData: string;
}

/**
 * 테스트 케이스 카드 컴포넌트
 *
 * 입력값과 출력값을 가로로 나란히 표시하고,
 * 각각 클립보드에 복사할 수 있는 버튼을 제공합니다.
 */
export function TestCaseCard({
  testCaseNumber,
  inputData,
  outputData,
}: TestCaseCardProps) {
  const [copiedInput, setCopiedInput] = useState(false);
  const [copiedOutput, setCopiedOutput] = useState(false);

  // 클립보드 복사 핸들러
  const handleCopy = async (text: string, type: "input" | "output") => {
    try {
      await navigator.clipboard.writeText(text);

      // 복사 성공 피드백
      if (type === "input") {
        setCopiedInput(true);
        setTimeout(() => setCopiedInput(false), 2000);
      } else {
        setCopiedOutput(true);
        setTimeout(() => setCopiedOutput(false), 2000);
      }
    } catch (error) {
      console.error("클립보드 복사 실패:", error);
    }
  };

  return (
    <Card className="py-4">
      <CardContent className="space-y-4">
        {/* 테스트 케이스 번호 */}
        <div className="text-lg font-semibold text-foreground">
          테스트 케이스 #{testCaseNumber}
        </div>

        {/* 입력값과 출력값 가로 배치 */}
        <div className="grid grid-cols-2 gap-4">
          {/* 입력값 */}
          <div className="space-y-2">
            <div className="flex items-center justify-between">
              <div className="text-sm font-medium text-foreground">입력값</div>
              <Button
                variant="ghost"
                size="icon"
                className="h-6 w-6"
                onClick={() => handleCopy(inputData, "input")}
                title="클립보드에 복사"
              >
                {copiedInput ? (
                  <Check className="h-4 w-4 text-green-600" />
                ) : (
                  <Copy className="h-4 w-4" />
                )}
              </Button>
            </div>
            <div className="bg-muted rounded-md p-3 max-h-32 overflow-auto">
              <pre className="text-sm font-mono whitespace-pre-wrap break-words">
                {inputData}
              </pre>
            </div>
          </div>

          {/* 출력값 */}
          <div className="space-y-2">
            <div className="flex items-center justify-between">
              <div className="text-sm font-medium text-foreground">출력값</div>
              <Button
                variant="ghost"
                size="icon"
                className="h-6 w-6"
                onClick={() => handleCopy(outputData, "output")}
                title="클립보드에 복사"
              >
                {copiedOutput ? (
                  <Check className="h-4 w-4 text-green-600" />
                ) : (
                  <Copy className="h-4 w-4" />
                )}
              </Button>
            </div>
            <div className="bg-muted rounded-md p-3 max-h-32 overflow-auto">
              <pre className="text-sm font-mono whitespace-pre-wrap break-words">
                {outputData}
              </pre>
            </div>
          </div>
        </div>
      </CardContent>
    </Card>
  );
}
