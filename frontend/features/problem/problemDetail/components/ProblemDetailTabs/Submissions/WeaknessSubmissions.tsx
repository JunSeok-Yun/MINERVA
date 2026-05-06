"use client";

import React, { useState, useEffect } from "react";
import { Eye, EyeOff, ChevronDown, ChevronUp, Maximize2 } from "lucide-react";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";
import { Button } from "@/components/ui/button";
import { ProblemType } from "@/features/problem/types/problemTypes";
import { formatDateTime } from "@/lib/utils";
import { useWeaknessSubmissions } from "../../../hooks/useSubmissions";
import { SearchBar } from "@/components/ui/SearchBar";
import { SubmitStatusText } from "@/features/problem/utils/SubmitStatusText";
import { Pagination } from "@/components/ui/Pagination";
import { WeaknessSubmissionDetail } from "@/features/problem/problemSolving/components/weakness/WeaknessSubmissionDetail";
import { useDebounce } from "@/hooks/useDebounce";
import { ErrorDisplay } from "@/components/common/ErrorDisplay";
import { usePathname } from "next/navigation";

interface MySubmissionsProps {
  problemType: ProblemType;
  problemId: string;
  submissionType: "mine" | "others";
  onExpandToTab?: (submissionId: number | string, submissionNo: number) => void;
}

export function WeaknessSubmissions({
  submissionType,
  problemId,
  onExpandToTab,
}: MySubmissionsProps) {
  // 시험 모드 감지
  const pathname = usePathname();
  const isExam = pathname.includes("/exam");

  // 핵심 답안 숨기기/보기 상태
  const [isCoreHidden, setIsCoreHidden] = useState(true);

  // 핵심 답안 숨기기/보기 토글
  const toggleCoreAnswers = () => {
    setIsCoreHidden(!isCoreHidden);
  };

  // 전체 답안 숨기기/보기 상태
  const [isAllHidden, setIsAllHidden] = useState(true);

  // 전체 답안 숨기기/보기 토글
  const toggleAllAnswers = () => {
    setIsAllHidden(!isAllHidden);
  };

  // 검색 상태
  const [searchQuery, setSearchQuery] = useState("");
  const debouncedSearchQuery = useDebounce(searchQuery, 300);

  // 확장된 행들의 submissionNo를 Set으로 관리 (여러 개 동시 확장 가능)
  const [expandedRows, setExpandedRows] = useState<Set<number>>(new Set());

  // Cursor 페이지네이션 상태
  const [currentCursor, setCurrentCursor] = useState<number | undefined>();

  // 검색어가 변경되면 페이지네이션 리셋
  useEffect(() => {
    setCurrentCursor(undefined);
  }, [debouncedSearchQuery]);

  // API 훅 호출
  // submissionType: "mine" | "others"
  const { data, isPending, error } = useWeaknessSubmissions({
    submissionType,
    problemId,
    lastSubmissionNo: currentCursor,
    userNickName: debouncedSearchQuery.trim() || undefined,
  });

  // 행 확장/축소 토글
  const toggleRow = (submissionNo: number) => {
    setExpandedRows((prev) => {
      const next = new Set(prev);
      if (next.has(submissionNo)) {
        next.delete(submissionNo);
      } else {
        next.add(submissionNo);
      }
      return next;
    });
  };

  // 탭으로 확장
  const handleExpandToTab = (submissionId: number | string, submissionNo: number) => {
    onExpandToTab?.(submissionId, submissionNo);
  };

  // 에러 처리
  if (error) return <ErrorDisplay error={error} />;

  // 데이터가 없으면 빈 배열로 처리 (로딩 중에도 UI 유지)
  const submissions = data?.submissions ?? [];

  // 페이지네이션 상태 계산
  const hasNext = submissions.length === 10;
  const hasPrevious = currentCursor !== undefined;

  // 다음 페이지 핸들러
  const handleNext = () => {
    if (submissions.length === 10) {
      const lastNo = submissions[submissions.length - 1].submissionNo;
      setCurrentCursor(lastNo);
    }
  };

  // 이전 페이지 핸들러
  const handlePrevious = () => {
    if (submissions.length > 0) {
      const firstNo = submissions[0].submissionNo;
      setCurrentCursor(firstNo - 1);
    }
  };

  return (
    <div className="space-y-4">
      {/* 테이블 헤더 섹션 */}
      {submissionType === "mine" ? (
        <></>
      ) : (
        <>
          <div className="flex items-center justify-between h-[50px]">
            <div className="justify-start text-muted-foreground">
              <p>다른 사람의 기록은 정답만 볼 수 있습니다</p>
            </div>
            <div className="justify-end">
              {/* // 다른 사람의 기록 조회 // 검색창 */}
              <SearchBar
                placeholder="닉네임으로 검색"
                onSearch={setSearchQuery}
                className=""
              />
            </div>
          </div>
        </>
      )}

      {/* 테이블 */}
      <div className="rounded-lg border border-border overflow-hidden">
        <Table className="table-fixed">
          <TableHeader>
            <TableRow>
              <TableHead className="w-[50px]"></TableHead>
              <TableHead className="w-[100px]">제출 번호</TableHead>
              {submissionType === "others" ? (
                <TableHead className="w-[100px]">유저</TableHead>
              ) : (
                <></>
              )}
              <TableHead className="text-center w-[200px]">제출 일시</TableHead>
              <TableHead className="text-center w-[150px]">
                <div className="flex items-center justify-center gap-2">
                  맞춘 핵심 답안 수
                  <button
                    onClick={toggleCoreAnswers}
                    className="p-1 hover:bg-accent rounded transition-colors"
                    aria-label={isCoreHidden ? "답안 보기" : "답안 숨기기"}
                  >
                    {isCoreHidden ? (
                      <Eye className="w-4 h-4 text-muted-foreground" />
                    ) : (
                      <EyeOff className="w-4 h-4 text-muted-foreground" />
                    )}
                  </button>
                </div>
              </TableHead>
              <TableHead className="text-center w-[150px]">
                <div className="flex items-center justify-center gap-2">
                  맞춘 전체 답안 수
                  <button
                    onClick={toggleAllAnswers}
                    className="p-1 hover:bg-accent rounded transition-colors"
                    aria-label={isAllHidden ? "답안 보기" : "답안 숨기기"}
                  >
                    {isAllHidden ? (
                      <Eye className="w-4 h-4 text-muted-foreground" />
                    ) : (
                      <EyeOff className="w-4 h-4 text-muted-foreground" />
                    )}
                  </button>
                </div>
              </TableHead>
              {!isExam && (
                <TableHead className="text-center w-[100px]">상태</TableHead>
              )}
              {onExpandToTab && (
                <TableHead className="text-center w-[120px]">
                  답안 보기
                </TableHead>
              )}
            </TableRow>
          </TableHeader>
          <TableBody>
            {submissions.length === 0 ? (
              <TableRow>
                <TableCell
                  colSpan={
                    submissionType === "others"
                      ? onExpandToTab
                        ? isExam ? 7 : 8
                        : isExam ? 6 : 7
                      : onExpandToTab
                      ? isExam ? 6 : 7
                      : isExam ? 5 : 6
                  }
                  className="h-24 text-center text-muted-foreground"
                >
                  제출 기록이 없습니다.
                </TableCell>
              </TableRow>
            ) : (
              submissions.map((submission) => {
                const isExpanded = expandedRows.has(submission.submissionNo);
                return (
                  <React.Fragment key={submission.submissionNo}>
                    {/* 메인 행 */}
                    <TableRow className="hover:bg-accent transition-colors">
                      {/* 확장/축소 버튼 */}
                      <TableCell className="text-center">
                        <Button
                          variant="ghost"
                          size="sm"
                          onClick={() => toggleRow(submission.submissionNo)}
                          className="h-8 w-8 p-0"
                        >
                          {isExpanded ? (
                            <ChevronUp className="h-4 w-4" />
                          ) : (
                            <ChevronDown className="h-4 w-4" />
                          )}
                        </Button>
                      </TableCell>

                      {/* 제출 번호 */}
                      <TableCell className="font-medium text-muted-foreground">
                        {submission.submissionNo}
                      </TableCell>

                      {/* 제출 유저 닉네임*/}
                      {/* 다른 사람의 제출만 닉네임 보여주기 */}
                      {submissionType === "others" ? (
                        <TableCell className="font-medium text-muted-foreground">
                          {submission.userNickname}
                        </TableCell>
                      ) : (
                        <></>
                      )}

                      {/* 제출 일시 */}
                      <TableCell className="text-center text-muted-foreground">
                        {formatDateTime(submission.submittedAt)}
                      </TableCell>

                      {/* 맞춘 핵심 답안 수 */}
                      <TableCell className="text-center text-muted-foreground">
                        {isCoreHidden ? (
                          <EyeOff className="w-4 h-4 text-muted-foreground mx-auto" />
                        ) : (
                          submission.coreCorrectCount
                        )}
                      </TableCell>

                      {/* 맞춘 전체 답안 수 */}
                      <TableCell className="text-center text-muted-foreground">
                        {isAllHidden ? (
                          <EyeOff className="w-4 h-4 text-muted-foreground mx-auto" />
                        ) : (
                          submission.totalCorrectCount
                        )}
                      </TableCell>

                      {/* 상태 - 시험모드에서는 숨김 */}
                      {!isExam && (
                        <TableCell className="text-center">
                          <SubmitStatusText
                            submitStatus={submission.passed ? "PASS" : "FAIL"}
                          />
                        </TableCell>
                      )}

                      {/* 답안 보기 버튼 */}
                      {onExpandToTab && (
                        <TableCell className="text-center">
                          <Button
                            variant="outline"
                            size="sm"
                            onClick={() =>
                              handleExpandToTab(
                                submission.submissionId,
                                submission.submissionNo
                              )
                            }
                            className="w-[80px]"
                          >
                            <Maximize2 className="h-3 w-3 mr-1" />
                            확장
                          </Button>
                        </TableCell>
                      )}
                    </TableRow>

                    {/* 드롭다운 행 */}
                    <TableRow key={`${submission.submissionNo}-detail`}>
                      <TableCell
                        colSpan={
                          submissionType === "others"
                            ? onExpandToTab
                              ? isExam ? 7 : 8
                              : isExam ? 6 : 7
                            : onExpandToTab
                            ? isExam ? 6 : 7
                            : isExam ? 5 : 6
                        }
                        className="p-0 !whitespace-normal"
                      >
                        <div
                          className={`tag-expand ${
                            isExpanded ? "tag-expand-open" : "tag-expand-closed"
                          }`}
                        >
                          <div>
                            <div className="h-[400px] px-4 bg-muted/30">
                              <WeaknessSubmissionDetail
                                submissionId={submission.submissionId}
                              />
                            </div>
                          </div>
                        </div>
                      </TableCell>
                    </TableRow>
                  </React.Fragment>
                );
              })
            )}
          </TableBody>
        </Table>
      </div>

      {/* Cursor 페이지네이션 */}
      {submissions.length > 0 && (
        <Pagination
          mode="cursor"
          hasNext={hasNext}
          hasPrevious={hasPrevious}
          onNext={handleNext}
          onPrevious={handlePrevious}
        />
      )}
    </div>
  );
}
