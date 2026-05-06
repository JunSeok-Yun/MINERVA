"use client";

import { useState, useEffect } from "react";
import { useRouter } from "next/navigation";
import { Plus } from "lucide-react";
import { useExamsByStatus } from "@/features/evaluate/hooks/useTests";
import TestDetailModal from "@/features/evaluate/components/TestDetailModal";
import DraftTestsSection from "@/features/evaluate/components/DraftTestsSection";
import ActiveTestsSection from "@/features/evaluate/components/ActiveTestsSection";
import CompletedTestsSection from "@/features/evaluate/components/CompletedTestsSection";
import { Test } from "@/features/evaluate/types/evaluateTypes";
import { getDraftExam, deleteDraftExam } from "@/features/evaluate/api/examApi";
import Image from "next/image";
import Link from "next/link";

interface DraftTest {
  id: string;
  testName: string;
  startTime: string;
  endTime: string;
  questions: any[];
  lastSaved: string;
}

type TabType = "draft" | "active" | "completed";

export default function DashboardPage() {
  const router = useRouter();
  const [selectedTest, setSelectedTest] = useState<Test | null>(null);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [draftTests, setDraftTests] = useState<DraftTest[]>([]);
  const [activeTab, setActiveTab] = useState<TabType>("active");
  const [isDraftLoading, setIsDraftLoading] = useState(false);
  const [draftError, setDraftError] = useState<Error | null>(null);

  // 페이지 로드 시 모든 시험 정보를 가져옵니다.
  const {
    tests: activeTests,
    isPending: isActiveLoading,
    error: activeError,
  } = useExamsByStatus("active", true);
  const {
    tests: preparingTests,
    isPending: isPreparingLoading,
    error: preparingError,
  } = useExamsByStatus("prepared", true);
  const {
    tests: completedTests,
    isPending: isCompletedLoading,
    error: completedError,
  } = useExamsByStatus("completed", true);

  // 전체 로딩 및 에러 상태
  const isPending =
    isActiveLoading ||
    isPreparingLoading ||
    isCompletedLoading ||
    isDraftLoading;
  const error = activeError || preparingError || completedError || draftError;

  // 페이지 로드 시 임시저장된 시험 정보를 가져옵니다.
  useEffect(() => {
    setIsDraftLoading(true);
    setDraftError(null);

    getDraftExam()
      .then((response) => {
        // draftId와 draftData가 모두 있을 때만 draft 표시
        if (response?.data?.draftId && response?.data?.draftData) {
          const draft: DraftTest = {
            id: response.data.draftId.toString(),
            testName: response.data.draftData.examTitle,
            startTime: response.data.draftData.startTime,
            endTime: response.data.draftData.endTime,
            questions: response.data.draftData.problems,
            lastSaved: new Date().toISOString(),
          };
          setDraftTests([draft]);
        } else {
          // draftId나 draftData가 null이면 draft가 없는 것
          setDraftTests([]);
        }
      })
      .catch((err) => {
        console.error("Failed to fetch draft:", err);
        // 404 에러면 draft가 없는 것이므로 빈 배열
        if (err.response?.status === 404) {
          setDraftTests([]);
        } else {
          setDraftError(err);
        }
      })
      .finally(() => {
        setIsDraftLoading(false);
      });
  }, []);

  const handleDeleteDraft = async (id: string) => {
    try {
      // 서버에서 draft 삭제
      await deleteDraftExam();
      // 로컬 state에서도 제거
      setDraftTests([]);
    } catch (error) {
      console.error("Failed to delete draft:", error);
    }
  };

  const handleCardClick = (testId: string) => {
    // 현재 탭에 따라 적절한 배열에서 시험 찾기
    let test: Test | undefined;
    if (activeTab === "active") {
      test = activeTests.find((t) => t.id === testId);
    } else if (activeTab === "draft") {
      test = preparingTests.find((t) => t.id === testId);
    } else {
      test = completedTests.find((t) => t.id === testId);
    }

    if (test) {
      setSelectedTest(test);
      setIsModalOpen(true);
    }
  };

  const handleCloseModal = () => {
    setIsModalOpen(false);
    setSelectedTest(null);
  };

  if (isPending) {
    return (
      <div className="min-h-screen bg-gray-50">

        <main className="container mx-auto px-6 py-10">
          <div className="flex justify-center items-center h-64">
            <p className="text-gray-500">로딩 중...</p>
          </div>
        </main>
      </div>
    );
  }

  if (error) {
    return (
      <div className="min-h-screen bg-gray-50">

        <main className="container mx-auto px-6 py-10">
          <div className="flex justify-center items-center h-64">
            <p className="text-red-500">에러가 발생했습니다: {error.message}</p>
          </div>
        </main>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50">
      {/* <header className="bg-white shadow-sm sticky top-0 z-10">
        <nav className="container mx-auto px-6 flex justify-between items-center">
          <Link href="/" className="flex items-center">
            <Image
              src="/LOGO.png"
              alt="Minerva Logo"
              width={100}
              height={40}
              priority
              className="object-contain"
              unoptimized={true} // 투명 배경 제거 막기위해
            />
          </Link>
          <button
            onClick={() => router.push("/company/dashboard/create")}
            className="bg-blue-600 hover:bg-blue-700 text-white font-bold py-2 px-4 rounded-lg flex items-center transition-colors duration-300 shadow-sm hover:shadow-md"
          >
            <Plus className="mr-2 h-5 w-5" />
            새로운 시험 만들기
          </button>
        </nav>
      </header> */}

      <main className="container mx-auto px-6 py-10">
        <h1 className="text-3xl font-bold text-gray-900 mb-8">
          시험 관리 대시보드
        </h1>

        {/* 탭 네비게이션 */}
        <div className="mb-6">
          <div className="border-b border-gray-200">
            <nav className="-mb-px flex space-x-8">
              <button
                onClick={() => setActiveTab("active")}
                className={`whitespace-nowrap pb-4 px-1 border-b-2 font-medium text-sm transition-colors text-blue-600 hover:text-blue-700 ${
                  activeTab === "active"
                    ? "border-blue-600"
                    : "border-transparent"
                }`}
              >
                진행 중인 시험
                <span className="ml-2 bg-blue-100 text-blue-600 py-0.5 px-2 rounded-full text-xs font-semibold">
                  {activeTests.length}
                </span>
              </button>
              <button
                onClick={() => setActiveTab("draft")}
                className={`whitespace-nowrap pb-4 px-1 border-b-2 font-medium text-sm transition-colors text-yellow-600 hover:text-yellow-700 ${
                  activeTab === "draft"
                    ? "border-yellow-600"
                    : "border-transparent"
                }`}
              >
                준비 중인 시험
                <span className="ml-2 bg-yellow-100 text-yellow-600 py-0.5 px-2 rounded-full text-xs font-semibold">
                  {preparingTests.length + draftTests.length}
                </span>
              </button>
              <button
                onClick={() => setActiveTab("completed")}
                className={`whitespace-nowrap pb-4 px-1 border-b-2 font-medium text-sm transition-colors text-green-600 hover:text-green-700 ${
                  activeTab === "completed"
                    ? "border-green-600"
                    : "border-transparent"
                }`}
              >
                완료된 시험
                <span className="ml-2 bg-green-100 text-green-600 py-0.5 px-2 rounded-full text-xs font-semibold">
                  {completedTests.length}
                </span>
              </button>
            </nav>
          </div>
        </div>

        {/* 탭 컨텐츠 */}
        <div className="mt-6">
          {activeTab === "draft" && (
            <div className="space-y-6">
              {/* localStorage 임시저장 */}
              <DraftTestsSection
                draftTests={draftTests}
                onDeleteDraft={handleDeleteDraft}
              />

              {/* API에서 가져온 준비 중인 시험 (confirmed: false) */}
              {preparingTests.length > 0 && (
                <ActiveTestsSection
                  tests={preparingTests}
                  isLoading={isPending}
                  onTestClick={handleCardClick}
                />
              )}
            </div>
          )}
          {activeTab === "active" && (
            <ActiveTestsSection
              tests={activeTests}
              isLoading={isPending}
              onTestClick={handleCardClick}
            />
          )}
          {activeTab === "completed" && (
            <CompletedTestsSection
              tests={completedTests}
              isLoading={isPending}
              onTestClick={handleCardClick}
            />
          )}
        </div>
      </main>

      <TestDetailModal
        test={selectedTest}
        isOpen={isModalOpen}
        onClose={handleCloseModal}
      />
    </div>
  );
}
