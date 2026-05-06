"use client";

// 1. React, Next.js
import React, { useState } from "react";
import { useRouter } from "next/navigation";

// 2. 외부 라이브러리
import { v4 as uuidv4 } from "uuid";

// 3. 내부 절대경로
import { useAuthStore } from "@/features/auth/stores/useAuthStore";
import {
    createDebuggingProblem,
    createAssignmentProblem,
    createIntentProblem,
    createCodeReviewProblem,
    validateDebuggingProblem,
    validateAssignmentProblem,
} from "@/features/createproblem/api/problemApi";
import type {
    ProblemType,
    ProblemMode,
    IntentAnswer,
    CodeReviewAnswer,
    ValidateDebuggingRequest,
    ValidateAssignmentRequest,
    BaseInfo,
} from "@/features/createproblem/api/types";

import CreateProblemTitle from "@/features/createproblem/BaseInfo/CreateProblemTitle";
import TagSelector from "@/features/createproblem/BaseInfo/TagSelector";
import ProblemModeSelector from "@/features/createproblem/BaseInfo/ProblemModeSelector";
import ProblemTypeSelector from "@/features/createproblem/BaseInfo/ProblemTypeSelector";
import MarkdownSection from "@/features/createproblem/MarkdownSection";
import ProblemConstraintsSection from "@/features/createproblem/BaseInfo/ProblemConstraintsSection";
import TestCaseSection, {
    TestCase,
} from "@/features/createproblem/TestCaseSection";
import { MonacoCodeEditor } from "@/features/createproblem/MonacoEditor";
import { Highlight } from "@/features/createproblem/shared/types";
import IntentQuestionUI from "@/features/createproblem/IntentQuestion/IntentQuestionUI";
import CodeReviewUI from "@/features/createproblem/CodeReview/CodeReviewUI";
import HelperTooltip from "@/features/createproblem/components/HelperTooltip";

// 4. 타입

export default function CreateProblemPage() {
    // 기본 정보
    const [title, setTitle] = useState("");
    const [selectedTags, setSelectedTags] = useState<string[]>([]);
    // const [problemMode, setProblemMode] = useState<"normal" | "exam">("normal");
    const [problemType, setProblemType] = useState("");
    const [description, setDescription] = useState("");
    const [timeoutMs, setTimeoutMs] = useState(5000);
    const [memoryLimitMb, setMemoryLimitMb] = useState(256);

    // 테스트 케이스
    const [testCases, setTestCases] = useState<TestCase[]>([
        { id: uuidv4(), input: "", output: "", hidden: false },
    ]);

    // Monaco 에디터 상태
    const [code, setCode] = useState("");
    const [highlights, setHighlights] = useState<Highlight[]>([]);
    const [language, setlanguage] = useState("java");

    // 디버그/과제용 파일 구조 데이터 (API 전송용)
    const [fileStructureData, setFileStructureData] = useState<
        Array<{ filePath: string; content: string }>
    >([]);

    // Auth 스토어
    const { user } = useAuthStore();
    const router = useRouter();

    // 로딩 상태
    const [isSubmitting, setIsSubmitting] = useState(false);
    const [isValidating, setisValidating] = useState(false);

    // 상수
    // 태그들
    const [availableTags, setavailableTags] = useState<string[]>([]);

    // 문제 유형
    const problemTypes = ["디버그", "과제", "리뷰-의도", "리뷰-취약점"];

    // 조건부 렌더링을 위한 헬퍼
    const needsTestCases = problemType === "디버그";
    const isReviewType =
        problemType === "리뷰-의도" || problemType === "리뷰-취약점";
    const showContent = problemType !== ""; // 문제 유형이 선택되었을 때만 하단 섹션 표시

    // 핸들러
    const handleTagToggle = (tag: string) => {
        setSelectedTags((prev) =>
            prev.includes(tag) ? prev.filter((t) => t !== tag) : [...prev, tag]
        );
    };

    const addTestCase = () => {
        setTestCases((prev) => [
            ...prev,
            { id: uuidv4(), input: "", output: "", hidden: false },
        ]);
    };

    const removeTestCase = (id: string) => {
        if (testCases.length > 1) {
            setTestCases((prev) => prev.filter((tc) => tc.id !== id));
        }
    };

    const updateTestCase = (
        id: string,
        field: keyof TestCase,
        value: string | boolean
    ) => {
        setTestCases((prev) =>
            prev.map((tc) => (tc.id === id ? { ...tc, [field]: value } : tc))
        );
    };

    // MonacoCodeEditor에서 폴더 데이터 받기 (디버그/과제용)
    const handleFileStructureChange = (
        files: Array<{ filePath: string; content: string }>
    ) => {
        console.log(
            "📥 page.tsx가 fileStructureData 받음:",
            files.length,
            "개 파일"
        );
        setFileStructureData(files);
    };

    // 문제 유형 변환 함수
    const convertProblemType = (type: string): ProblemType => {
        const typeMap: Record<string, ProblemType> = {
            디버그: "DEBUGGING",
            과제: "ASSIGNMENT",
            "리뷰-의도": "INTENT",
            "리뷰-취약점": "CODE_REVIEW",
        };
        return typeMap[type] || "DEBUGGING";
    };

    // 문제 모드 변환 함수
    // const convertProblemMode = (mode: string): ProblemMode => {
    //     return mode === "exam" ? "EXAM" : "PRACTICE";
    // };

    const handleValidate = async () => {
        if (fileStructureData.length === 0) {
            alert("프로젝트 폴더를 업로드해주세요.");
            return; // 검증 종료
        }

        setisValidating(true);

        try {
            let response;
            if (problemType === "디버그") {
                const requestBody: ValidateDebuggingRequest = {
                    entryPoint: "Main.java",
                    language,
                    files: fileStructureData.map((file) => ({
                        path: file.filePath,
                        content: file.content,
                    })),
                    data: testCases.map((tc) => ({
                        input: tc.input,
                        output: tc.output,
                    })),
                };
                console.log(requestBody);
                response = await validateDebuggingProblem(requestBody);
                // console.log("히히발싸")
                console.log(response);
                // 과제다 과제다 과제다 과제다 과제다 과제다 과제다 과제다 과제다 과제다
            } else if (problemType === "과제") {
                const requestBody: ValidateAssignmentRequest = {
                    language,
                    files: fileStructureData.map((file) => ({
                        path: file.filePath,
                        content: file.content,
                    })),
                };
                response = await validateAssignmentProblem(requestBody);
                console.log(response);
            } else {
                alert("이 문제 유형은 검증 기능이 지원되지 않습니다.");
                return;
            }
            if (response.data.passed) {
                alert(`✅ 검증 성공!\n\n${response.message}`);
            } else {
                alert(
                    `❌ 검증 실패\n\n${
                        response.message
                    }\n\n상세: ${JSON.stringify(response.data)}`
                    // }\n\n상세: ${JSON.stringify(response.data.testCases)}`
                );
            }
        } catch (error: any) {
            const errorMessage =
                error.response?.data?.message ||
                error.message ||
                "검증 중 오류가 발생했습니다.";
            console.log(error);
            alert(`❌ 검증 오류\n\n${errorMessage}`);
        } finally {
            setisValidating(false);
        }
    };

    const handleSubmit = async () => {
        // 유효성 검사
        if (!problemType) {
            alert("문제 유형을 선택해주세요.");
            return;
        }

        if (!title.trim()) {
            alert("제목을 입력해주세요.");
            return;
        }

        if (!user?.username || !user?.email) {
            alert("로그인 정보를 확인할 수 없습니다.");
            return;
        }

        // 리뷰 유형일 때만 코드 체크
        if (isReviewType && !code.trim()) {
            alert("코드를 입력해주세요.");
            return;
        }

        // 리뷰 유형일 때 하이라이트 체크
        if (isReviewType && highlights.length === 0) {
            alert(
                "최소 하나 이상의 코드 영역을 하이라이트하고 댓글을 작성해주세요."
            );
            return;
        }

        setIsSubmitting(true);

        try {
            const baseInfo: BaseInfo = {
                problemType: convertProblemType(problemType),
                problemMode: "PRACTICE",
                // authorUserName: user.username,
                // authorUserEmail: user.email,
                title: title.trim(),
                description: description.trim(),
                status: "PENDING" as const,
                tags: selectedTags,
            };

            // 리뷰-의도 문제 생성
            if (problemType === "리뷰-의도") {
                const answers: IntentAnswer[] = [];
                let questionNumber = 1;

                for (let i = 0; i < highlights.length; i++) {
                    const highlight = highlights[i];

                    // highlight.comment는 "질문|||정답" 형식으로 저장됨
                    const [question, answer] = (highlight.comment || "|||").split("|||");

                    if (question.trim() && answer.trim()) {
                        const answerObj = {
                            questionNumber: questionNumber++,
                            question: question.trim(),
                            answer: answer.trim(),
                            startLine: highlight.start.line,
                            endLine: highlight.end.line,
                        };
                        answers.push(answerObj);
                    } else {
                        console.log(`  ❌ Q&A 쌍 추출 실패 (비어있음)`);
                    }
                }

                if (answers.length === 0) {
                    alert("질문과 답변을 최소 하나 이상 작성해주세요.");
                    setIsSubmitting(false);
                    return;
                }

                // 의도 문제 requestBody
                const requestBody = {
                    baseInfo,
                    content: code,
                    language,
                    answers,
                };

                await createIntentProblem(requestBody);
            }
            // 리뷰-취약점 문제 생성
            else if (problemType === "리뷰-취약점") {
                const answers: CodeReviewAnswer[] = [];
                let answerNumber = 1;

                for (let i = 0; i < highlights.length; i++) {
                    const highlight = highlights[i];

                    // highlight.comment에 취약점 설명이 저장됨
                    if (highlight.comment && highlight.comment.trim()) {
                        const answer = {
                            answerNumber: answerNumber++,
                            answer: highlight.comment.trim(),
                            startLine: highlight.start.line,
                            endLine: highlight.end.line,
                            isCore: false, // 기본값으로 false 설정
                        };
                        console.log(`  ✅ 답변 추출:`, answer);
                        answers.push(answer);
                    }
                }

                if (answers.length === 0) {
                    alert("취약점 설명을 최소 하나 이상 작성해주세요.");
                    setIsSubmitting(false);
                    return;
                }

                const requestBody = {
                    baseInfo,
                    content: code,
                    language,
                    correctCount: answers.length, // 모든 답변을 core로 취급
                    answers: answers.map(a => ({ ...a, isCore: true })), // 모두 core로 설정
                };

                await createCodeReviewProblem(requestBody);
            }
            // 디버그 문제 생성
            else if (problemType === "디버그") {
                // let finalEntryPoint: string | null = null;

                // const modifiedFiles = fileStructureData.map((f) => {
                //     const lowerCasePath = f.filePath.toLowerCase();
                //     if (
                //         lowerCasePath.includes("answer/main.java") ||
                //         lowerCasePath.includes("answer\\main.java")
                //     ) {
                //         // f.filePath = "Main.java";
                //         finalEntryPoint = "Main.java";
                //         return { ...f, filePath: "Main.java" };
                //     }
                //     return f;
                // });

                const requestBody = {
                    baseInfo,
                    language,
                    fileStructures: fileStructureData,
                    timeoutMs,
                    memoryLimitMb,
                    testCases: testCases.map((tc, index) => ({
                        testCaseNumber: index + 1,
                        inputData: tc.input,
                        outputData: tc.output,
                        isHidden: tc.hidden,
                    })),
                };
                console.log(requestBody);
                const testresponse = await createDebuggingProblem(requestBody);
                console.log(testresponse);
            }
            // 과제 문제 생성
            else if (problemType === "과제") {
                // 파일 구조 확인
                if (fileStructureData.length === 0) {
                    setIsSubmitting(false);
                    return;
                }

                const requestBody = {
                    baseInfo,
                    language,
                    fileStructures: fileStructureData,
                };

                console.log(requestBody);
                await createAssignmentProblem(requestBody);
            } else {
                alert("알 수 없는 문제 유형입니다.");
                setIsSubmitting(false);
                return;
            }

            // 리다이렉트 (alert 없이 바로 이동)
            router.push("/auth/learner/myproblem/created");
        } catch (error: any) {
            // ❌ 실패 처리

            const errorMessage =
                error.response?.data?.message ||
                error.message ||
                "문제 생성에 실패했습니다. 다시 시도해주세요.";

            alert(`❌ 문제 생성 실패\n\n${errorMessage}`);
        } finally {
            setIsSubmitting(false);
            console.log("=".repeat(80));
        }
    };

    return (
        <div className="min-h-screen bg-gray-50 py-8 px-4">
            <div className="max-w-7xl mx-auto">
                <h1 className="text-3xl font-bold mb-8">
                    문제 생성
                </h1>

                <div className="space-y-6">
                    {/* 기본 정보 섹션 */}
                    <div className="bg-white p-6 rounded-lg shadow space-y-6">
                        <h2 className="text-xl font-semibold">기본 정보</h2>

                        <CreateProblemTitle
                            label="제목"
                            title={title}
                            setTitle={setTitle}
                            placeholder="문제 제목을 입력하세요"
                        />

                        <TagSelector
                            selectedTags={selectedTags}
                            onToggle={handleTagToggle}
                        />

                        {/* <ProblemModeSelector
                                mode={problemMode}
                                onChange={setProblemMode}
                            /> */}

                        <ProblemTypeSelector
                            problemTypes={problemTypes}
                            selectedType={problemType}
                            onChange={setProblemType}
                        />
                    </div>

                    {/* 문제 유형 선택 안내 */}
                    {!showContent && (
                        <div className="bg-yellow-50 border border-yellow-200 rounded-lg p-4">
                            <p className="text-yellow-800 text-sm">
                                ⚠️ <strong>문제 유형을 선택해주세요.</strong>{" "}
                                선택한 유형에 따라 필요한 섹션이 표시됩니다.
                            </p>
                        </div>
                    )}

                    {/* 조건부 렌더링: 문제 유형이 선택된 경우에만 표시 */}
                    {showContent && (
                        <>
                            {/* 문제 유형 정보 표시 */}
                            <div className="bg-blue-50 border border-blue-200 rounded-lg p-4">
                                <p className="text-blue-800 text-sm">
                                    📋{" "}
                                    <strong>선택된 유형: {problemType}</strong>
                                    <br />
                                    {needsTestCases ? (
                                        <span className="text-xs">
                                            이 유형은 문제설명, 코드에디터,
                                            테스트케이스가 모두 필요합니다.
                                        </span>
                                    ) : (
                                        <span className="text-xs">
                                            이 유형은 문제설명과 코드에디터만
                                            필요합니다.
                                        </span>
                                    )}
                                </p>
                            </div>

                            {/* 문제 설명 섹션 - 모든 유형에서 필수 */}
                            <div className="bg-white p-6 rounded-lg shadow space-y-6">
                                <MarkdownSection
                                    value={description}
                                    onChange={setDescription}
                                />
                            </div>

                            {/* Monaco 에디터 섹션 */}
                            {/* 디버그/과제: 기존 MonacoCodeEditor 사용 */}
                            {!isReviewType && (
                                <div className="bg-white p-6 rounded-lg shadow space-y-4">
                                    {/* 폴더 구조 가이드 */}
                                    <div className="bg-blue-50 border border-blue-200 rounded-lg p-4">
                                        <div className="flex items-start gap-2">
                                            <div className="text-blue-600 mt-0.5">
                                                <svg className="w-5 h-5" fill="currentColor" viewBox="0 0 20 20">
                                                    <path fillRule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7-4a1 1 0 11-2 0 1 1 0 012 0zM9 9a1 1 0 000 2v3a1 1 0 001 1h1a1 1 0 100-2v-3a1 1 0 00-1-1H9z" clipRule="evenodd" />
                                                </svg>
                                            </div>
                                            <div className="flex-1">
                                                <h4 className="text-sm font-semibold text-blue-900 mb-2">📁 폴더 구조 규칙 (필수)</h4>
                                                <div className="text-sm text-blue-800 space-y-1">
                                                    <div className="font-mono bg-white rounded px-2 py-1.5 mb-2">
                                                        <div>{problemType === "디버그" ? "debugging" : "assignment"}/</div>
                                                        <div className="ml-4">├── problem/ <span className="text-gray-500">← 응시자에게 보여질 문제 파일 (읽기 전용)</span></div>
                                                        <div className="ml-4">└── answer/ <span className="text-gray-500">← 정답 코드 (응시자가 작성할 파일, 숨김)</span></div>
                                                    </div>
                                                    <ul className="list-disc list-inside space-y-1 text-xs">
                                                        <li><strong>problem/</strong> 폴더의 파일은 응시자에게 트리 구조로 보여집니다</li>
                                                        <li><strong>answer/</strong> 폴더의 파일은 응시자가 직접 작성하게 됩니다</li>
                                                        <li>두 폴더는 반드시 {problemType === "디버그" ? "debugging" : "assignment"} 폴더 바로 아래에 위치해야 합니다</li>
                                                    </ul>
                                                </div>
                                            </div>
                                        </div>
                                    </div>

                                    {/* 문제 만드는 법 툴팁 */}
                                    <div className="mb-3">
                                        <HelperTooltip
                                            title="문제 만드는 법?"
                                            content={
                                                problemType === "디버그"
                                                    ? [
                                                        "좌측 하단의 '📂 폴더 업로드' 버튼을 클릭하세요",
                                                        "위 폴더 구조 규칙에 맞는 프로젝트 폴더를 선택하세요",
                                                        "왼쪽 파일 트리에서 파일을 선택하여 코드를 확인할 수 있습니다",
                                                        "테스트 케이스를 추가하여 채점 기준을 설정하세요"
                                                    ]
                                                    : [
                                                        "좌측 하단의 '📂 폴더 업로드' 버튼을 클릭하세요",
                                                        "테스트할 프로젝트 폴더를 선택하세요",
                                                        "왼쪽 파일 트리에서 파일을 선택하여 코드를 확인할 수 있습니다",
                                                        "프로젝트 파일을 확인하세요"
                                                    ]
                                            }
                                        />
                                    </div>

                                    <MonacoCodeEditor
                                        mode="create"
                                        problemType={problemType}
                                        onCodeChange={setCode}
                                        onFileStructureChange={
                                            handleFileStructureChange
                                        }
                                    />
                                </div>
                            )}

                            {/* 리뷰-의도: 공유 UI 컴포넌트 사용 */}
                            {problemType === "리뷰-의도" && (
                                <div className="bg-white p-6 rounded-lg shadow space-y-4">
                                    <div className="mb-3">
                                        <HelperTooltip
                                            title="문제 만드는 법?"
                                            content={[
                                                "왼쪽 코드 에디터에서 질문하고 싶은 코드 영역을 드래그하세요",
                                                "우측 상단에 나타나는 '✍️ 정답 코멘트 달기' 버튼을 클릭하세요",
                                                "오른쪽 패널에 질문 카드가 생성됩니다",
                                                "질문 입력란에 응시자에게 물어볼 질문을 작성하세요",
                                                "모범 답안 입력란에 올바른 답변을 작성하세요"
                                            ]}
                                        />
                                    </div>
                                    <IntentQuestionUI
                                        code={code}
                                        setCode={setCode}
                                        language={language}
                                        highlights={highlights}
                                        onHighlightsChange={setHighlights}
                                    />
                                </div>
                            )}

                            {/* 리뷰-취약점: 공유 UI 컴포넌트 사용 */}
                            {problemType === "리뷰-취약점" && (
                                <div className="bg-white p-6 rounded-lg shadow space-y-4">
                                    <div className="mb-3">
                                        <HelperTooltip
                                            title="문제 만드는 법?"
                                            content={[
                                                "코드 에디터에서 취약점이 있는 여러 줄을 드래그하세요",
                                                "우측 상단에 나타나는 '✍️ 정답 코멘트 달기' 버튼을 클릭하세요",
                                                "코드 아래 나타난 입력창에 정답 설명을 작성하세요",
                                                "저장 버튼을 눌러 정답 코멘트를 등록하세요",
                                                "여러 개의 취약점을 찾아 각각 코멘트를 달 수 있습니다"
                                            ]}
                                        />
                                    </div>
                                    <CodeReviewUI
                                        code={code}
                                        setCode={setCode}
                                        language={language}
                                        highlights={highlights}
                                        onHighlightsChange={setHighlights}
                                    />
                                </div>
                            )}

                            {/* 테스트 케이스 섹션 - only 디버그 */}
                            {needsTestCases && (
                                <TestCaseSection
                                    testCases={testCases}
                                    onAdd={addTestCase}
                                    onRemove={removeTestCase}
                                    onUpdate={updateTestCase}
                                />
                            )}

                            {/* Memory, Timeout section */}
                            {needsTestCases && (
                                <ProblemConstraintsSection
                                    memoryLimitMb={memoryLimitMb}
                                    timeoutMs={timeoutMs}
                                    onUpdateMemoryLimit={setMemoryLimitMb}
                                    onUpdateTimeout={setTimeoutMs}
                                />
                            )}
                        </>
                    )}

                    {/* buttons */}
                    <div className="flex justify-between items-center">
                        {/* left */}
                        <div>

                        </div>
                        {/* right */}
                        <div className="flex justify-end gap-4">
                            <button
                                type="button"
                                className="px-6 py-2 border border-gray-300 rounded-lg hover:bg-gray-50"
                            >
                                취소
                            </button>

                            <button
                                type="button"
                                onClick={handleSubmit}
                                disabled={
                                    !showContent || isSubmitting || isValidating
                                }
                                className="px-6 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 disabled:bg-gray-300 disabled:cursor-not-allowed"
                            >
                                {isSubmitting ? "생성 중..." : "문제 생성"}
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
}
