"use client";

import { ReactNode, useState } from "react";
import { usePathname } from "next/navigation";
import { Tabs, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { Button } from "@/components/ui/button";
import { Panel, PanelGroup } from "react-resizable-panels";
import { X, HelpCircle } from "lucide-react";
import { CustomResizeHandle } from "./CustomResizeHandle";
import { useTour } from "@/features/problem/tour/useTour";
import type { ProblemType } from "@/features/problem/types/problemTypes";

export interface DynamicTab {
  id: string;
  label: string;
  content: ReactNode;
}

interface ProblemSolvingLayoutProps {
  title: string;
  problemType: ProblemType;
  leftPanel: ReactNode;
  rightPanel: ReactNode;
  submissionsPanel: ReactNode;
  onSubmit: () => void;
  // Controlled Tabs
  activeTab: string;
  onTabChange: (value: string) => void;
  // 동적 탭
  dynamicTabs?: DynamicTab[];
  onCloseTab?: (tabId: string) => void;
}

/**
 * ProblemSolving 공통 레이아웃
 *
 * 모든 문제 타입에서 공통으로 사용하는 레이아웃:
 * - 탭바 (문제 제목, 제출 기록, 동적 탭들)
 * - 2-Panel 레이아웃 (왼쪽/오른쪽)
 * - 하단 액션 바 (제출 버튼)
 *
 * Controlled Tabs 모드:
 * - activeTab, onTabChange로 외부에서 탭 상태 제어
 * - dynamicTabs로 동적으로 탭 추가/제거 가능
 */
export function ProblemSolvingLayout({
  title,
  problemType,
  leftPanel,
  rightPanel,
  submissionsPanel,
  onSubmit,
  activeTab,
  onTabChange,
  dynamicTabs = [],
  onCloseTab,
}: ProblemSolvingLayoutProps) {
  const pathname = usePathname();
  const [closingTabId, setClosingTabId] = useState<string | null>(null);

  // 투어 기능
  const { startTour } = useTour({
    problemType,
    autoStart: true,
  });

  // exam 모드 판단 및 버튼 텍스트 결정
  const isExam = pathname.includes('/exam');
  const problemNumber = title.match(/문제 (\d+)/)?.[1] || '';
  const buttonText = isExam && problemNumber
    ? `${problemNumber}번 문제 채점하기`
    : "제출하기";

  const handleCloseTab = (tabId: string) => {
    // 닫기 애니메이션 시작
    setClosingTabId(tabId);

    // 애니메이션 끝난 후 실제 제거
    setTimeout(() => {
      onCloseTab?.(tabId);
      setClosingTabId(null);
    }, 150); // CSS 애니메이션 duration과 동일
  };

  return (
    <Tabs value={activeTab} onValueChange={onTabChange} className="h-full flex flex-col p-3">
      {/* 단일 PanelGroup - 탭 전환 시에도 resize 상태 유지 */}
      <div className="flex-1 min-h-0">
        <PanelGroup direction="horizontal" id="problem-solving-panels">
          {/* 좌측 패널 - 카드 스타일로 탭과 통합 */}
          <Panel defaultSize={50} minSize={10} maxSize={90}>
            <div className="h-full border border-border rounded-lg bg-white/90 overflow-hidden flex flex-col">
              {/* 탭바 - 카드 내부 상단 */}
              <div className="border-b border-border px-3 py-2 bg-muted/30 shrink-0">
                <TabsList className="h-10">
                  <TabsTrigger value="solve" className="cursor-pointer" data-tour="problem-description">
                    {title}
                  </TabsTrigger>
                  <TabsTrigger value="submissions" className="cursor-pointer" data-tour="submission-history">
                    제출 기록
                  </TabsTrigger>
                  {dynamicTabs.map((tab) => (
                    <div
                      key={tab.id}
                      className={`relative flex items-center ${
                        closingTabId === tab.id ? 'tab-closing' : 'tab-new'
                      }`}
                    >
                      <TabsTrigger value={tab.id} className="pr-8 cursor-pointer">
                        {tab.label}
                      </TabsTrigger>
                      {onCloseTab && (
                        <button
                          onClick={(e) => {
                            e.stopPropagation();
                            handleCloseTab(tab.id);
                          }}
                          className="absolute right-1 top-1/2 -translate-y-1/2 h-5 w-5 rounded-sm opacity-60 hover:opacity-100 hover:bg-muted transition-opacity flex items-center justify-center"
                        >
                          <X className="h-3 w-3" />
                        </button>
                      )}
                    </div>
                  ))}
                </TabsList>
              </div>

              {/* 콘텐츠 영역 - 탭에 따라 조건부 렌더링 */}
              <div className="flex-1 overflow-auto">
                {activeTab === "solve" && <div className="h-full tab-content-enter">{leftPanel}</div>}
                {activeTab === "submissions" && <div className="h-full tab-content-enter">{submissionsPanel}</div>}
                {dynamicTabs.map((tab) => (
                  activeTab === tab.id && (
                    <div key={tab.id} className="h-full tab-content-enter">
                      {tab.content}
                    </div>
                  )
                ))}
              </div>
            </div>
          </Panel>

          {/* 리사이즈 핸들 */}
          <CustomResizeHandle />

          {/* 우측 패널 - 카드 스타일 + 상단 제출 버튼 */}
          <Panel defaultSize={50} minSize={10} maxSize={90}>
            <div className="h-full border border-border rounded-lg bg-white/90 overflow-hidden flex flex-col">
              {/* 상단 헤더 영역 - 좌측 탭바와 높이 맞춤 */}
              <div className="border-b border-border px-3 py-2 bg-muted/30 shrink-0 flex items-center justify-between">
                <div className="h-10 flex items-center">
                  <Button
                    variant="outline"
                    size="sm"
                    className="cursor-pointer gap-2"
                    onClick={startTour}
                  >
                    <HelpCircle className="w-4 h-4" />
                    도움말
                  </Button>
                </div>
                <div className="h-10 flex items-center">
                  <Button className="cursor-pointer" onClick={onSubmit} data-tour="submit-button">
                    {buttonText}
                  </Button>
                </div>
              </div>

              {/* 콘텐츠 영역 */}
              <div className="flex-1 overflow-auto">
                {rightPanel}
              </div>
            </div>
          </Panel>
        </PanelGroup>
      </div>
    </Tabs>
  );
}
