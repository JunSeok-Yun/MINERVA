"use client";

import { useState, useEffect, useRef, Suspense } from "react";
import { useRouter, useSearchParams } from "next/navigation";
import { useQueryClient } from "@tanstack/react-query";
import { QuestionType } from "@/features/evaluate/types/evaluateTypes";
import QuestionEditor, { QuestionEditorHandle } from "./QuestionEditor";
import QuestionEditorModal from "./QuestionEditorModal";
import { Question, DraftTest } from "./types";
import { saveDraftExam, publishExam, getDraftExam, getExamById, deleteDraftExam, checkDraftExists, CreateExamRequest, ProblemRequest } from "@/features/evaluate/api/examApi";
import { toLocalDateTime } from "@/lib/utils";

function CreateTestPageContent() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const queryClient = useQueryClient();
  const draftId = searchParams.get("draftId");
  const examId = searchParams.get("examId");

  const [examName, setExamName] = useState("");
  const [startTime, setStartTime] = useState("");
  const [endTime, setEndTime] = useState("");
  const [questions, setQuestions] = useState<Question[]>([]);
  const [editingQuestion, setEditingQuestion] = useState<Question | null>(null);
  const [currentDraftId, setCurrentDraftId] = useState<string | null>(draftId);
  const questionEditorRef = useRef<QuestionEditorHandle>(null);

  // 자동 저장 상태
  const [lastSavedTime, setLastSavedTime] = useState<Date | null>(null);
  const [isAutoSaving, setIsAutoSaving] = useState(false);
  const [, forceUpdate] = useState({});
  const draftCheckDone = useRef(false); // draft 체크 완료 여부

  // draft 불러오기 (examId 또는 draftId가 있을 때)
  useEffect(() => {
    if (!examId && !draftId) return;

    const loadDraftExam = async () => {
      try {
        if (examId) {
          // examId가 있으면 특정 시험 조회
          const response = await getExamById(examId);
          const examData = response.data;

          // 시험 기본 정보 설정
          setExamName(examData.examTitle);

          // ISO 시간을 datetime-local 형식으로 변환
          const formatDateTime = (isoString: string) => {
            return isoString.slice(0, 16); // "YYYY-MM-DDTHH:mm"
          };
          setStartTime(formatDateTime(examData.startTime));
          setEndTime(formatDateTime(examData.endTime));

          // ProblemRequest[]를 Question[]로 변환
          const convertedQuestions: Question[] = examData.problems.map((problem, index) => {
            const baseQuestion = {
              id: Date.now() + index,
              title: problem.title,
              description: problem.description || '',
            };

            // problemType에 따라 적절한 Question 타입으로 변환
            if (problem.problemType === 'CODE_REVIEW') {
              return {
                ...baseQuestion,
                type: QuestionType.CODE_REVIEW,
                solutionCode: problem.content || '',
                language: problem.language || 'java',
                solutionReviews: (problem.answers || []).map((answer: any) => ({
                  content: answer.answer,
                  startLine: answer.startLine,
                  endLine: answer.endLine,
                })),
              } as Question;
            }

            if (problem.problemType === 'INTENT') {
              return {
                ...baseQuestion,
                type: QuestionType.INTENT,
                solutionCode: problem.content || '',
                language: problem.language || 'java',
                solutionReviews: (problem.answers || []).map((answer: any) => ({
                  content: answer.answer,
                  startLine: answer.startLine,
                  endLine: answer.endLine,
                })),
              } as Question;
            }

            if (problem.problemType === 'ASSIGNMENT') {
              return {
                ...baseQuestion,
                type: QuestionType.ASSIGNMENT,
                language: problem.language || 'java',
                fileStructures: problem.fileStructures || [],
                solutionReviews: [],
              } as Question;
            }

            if (problem.problemType === 'DEBUGGING') {
              return {
                ...baseQuestion,
                type: QuestionType.DEBUG,
                language: problem.language || 'java',
                timeoutMs: problem.timeoutMs || 3000,
                memoryLimitMb: problem.memoryLimitMb || 256,
                fileStructures: problem.fileStructures || [],
                testCases: problem.testCases || [],
                solutionReviews: [],
              } as Question;
            }

            // 기본값 (CODE_REVIEW)
            return {
              ...baseQuestion,
              type: QuestionType.CODE_REVIEW,
              solutionReviews: [],
            } as Question;
          });

          setQuestions(convertedQuestions);
        } else {
          // draftId가 있으면 draft 조회
          const response = await getDraftExam();
          const draftData = response.data.draftData;

          // 시험 기본 정보 설정
          setExamName(draftData.examTitle);

          // ISO 시간을 datetime-local 형식으로 변환
          const formatDateTime = (isoString: string) => {
            return isoString.slice(0, 16); // "YYYY-MM-DDTHH:mm"
          };
          setStartTime(formatDateTime(draftData.startTime));
          setEndTime(formatDateTime(draftData.endTime));

          // ProblemRequest[]를 Question[]로 변환
          const convertedQuestions: Question[] = draftData.problems.map((problem, index) => {
            const baseQuestion = {
              id: Date.now() + index,
              title: problem.title,
              description: problem.description,
            };

            // problemType에 따라 적절한 Question 타입으로 변환
            if (problem.problemType === 'CODE_REVIEW') {
              const p = problem as any; // CodeReviewProblemRequest
              return {
                ...baseQuestion,
                type: QuestionType.CODE_REVIEW,
                solutionCode: p.content,
                language: p.language,
                solutionReviews: (p.answers || []).map((answer: any) => ({
                  content: answer.answer,
                  startLine: answer.startLine,
                  endLine: answer.endLine,
                })),
              } as Question;
            }

            if (problem.problemType === 'INTENT') {
              const p = problem as any; // IntentProblemRequest
              return {
                ...baseQuestion,
                type: QuestionType.INTENT,
                solutionCode: p.content,
                language: p.language,
                solutionReviews: (p.answers || []).map((answer: any) => ({
                  content: answer.answer,
                  startLine: answer.startLine,
                  endLine: answer.endLine,
                })),
              } as Question;
            }

            if (problem.problemType === 'ASSIGNMENT') {
              const p = problem as any; // AssignmentProblemRequest
              return {
                ...baseQuestion,
                type: QuestionType.ASSIGNMENT,
                language: p.language,
                fileStructures: p.fileStructures || [],
                solutionReviews: [],
              } as Question;
            }

            if (problem.problemType === 'DEBUGGING') {
              const p = problem as any; // DebuggingProblemRequest
              return {
                ...baseQuestion,
                type: QuestionType.DEBUG,
                language: p.language,
                timeoutMs: p.timeoutMs,
                memoryLimitMb: p.memoryLimitMb,
                fileStructures: p.fileStructures || [],
                testCases: p.testCases || [],
                solutionReviews: [],
              } as Question;
            }

            // 기본값 (CODE_REVIEW)
            return {
              ...baseQuestion,
              type: QuestionType.CODE_REVIEW,
              solutionReviews: [],
            } as Question;
          });

          setQuestions(convertedQuestions);
        }
      } catch (error) {
        console.error('Failed to load draft exam:', error);
        alert('임시 저장된 시험을 불러오는데 실패했습니다.');
      }
    };

    loadDraftExam();
  }, [examId, draftId]);

  // 새 시험 만들기 시 draft 존재 여부 확인
  useEffect(() => {
    // examId나 draftId가 있으면 체크하지 않음 (이미 특정 시험을 편집 중)
    if (examId || draftId) return;

    // 이미 체크했으면 중복 실행 방지
    if (draftCheckDone.current) return;

    const checkExistingDraft = async () => {
      try {
        draftCheckDone.current = true; // 체크 시작 시 플래그 설정
        const exists = await checkDraftExists();

        if (exists) {
          const userChoice = confirm(
            "임시저장된 시험 데이터가 있습니다.\n\n" +
            "「확인」을 누르면 임시저장된 데이터를 이어서 작성합니다.\n" +
            "「취소」를 누르면 임시저장된 데이터를 삭제하고 새로 만듭니다."
          );

          if (userChoice) {
            // 확인 → 이어서 작성
            const response = await getDraftExam();
            const draftData = response.data.draftData;

            // 시험 기본 정보 설정
            setExamName(draftData.examTitle);

            // ISO 시간을 datetime-local 형식으로 변환
            const formatDateTime = (isoString: string) => {
              return isoString.slice(0, 16); // "YYYY-MM-DDTHH:mm"
            };
            setStartTime(formatDateTime(draftData.startTime));
            setEndTime(formatDateTime(draftData.endTime));

            // ProblemRequest[]를 Question[]로 변환
            const convertedQuestions: Question[] = draftData.problems.map((problem, index) => {
              const baseQuestion = {
                id: Date.now() + index,
                title: problem.title,
                description: problem.description,
              };

              // problemType에 따라 적절한 Question 타입으로 변환
              if (problem.problemType === 'CODE_REVIEW') {
                const p = problem as any;
                return {
                  ...baseQuestion,
                  type: QuestionType.CODE_REVIEW,
                  solutionCode: p.content,
                  language: p.language,
                  solutionReviews: (p.answers || []).map((answer: any) => ({
                    content: answer.answer,
                    startLine: answer.startLine,
                    endLine: answer.endLine,
                  })),
                } as Question;
              }

              if (problem.problemType === 'INTENT') {
                const p = problem as any;
                return {
                  ...baseQuestion,
                  type: QuestionType.INTENT,
                  solutionCode: p.content,
                  language: p.language,
                  solutionReviews: (p.answers || []).map((answer: any) => ({
                    content: answer.answer,
                    startLine: answer.startLine,
                    endLine: answer.endLine,
                  })),
                } as Question;
              }

              if (problem.problemType === 'ASSIGNMENT') {
                const p = problem as any;
                return {
                  ...baseQuestion,
                  type: QuestionType.ASSIGNMENT,
                  language: p.language,
                  fileStructures: p.fileStructures || [],
                  solutionReviews: [],
                } as Question;
              }

              if (problem.problemType === 'DEBUGGING') {
                const p = problem as any;
                return {
                  ...baseQuestion,
                  type: QuestionType.DEBUG,
                  language: p.language,
                  timeoutMs: p.timeoutMs,
                  memoryLimitMb: p.memoryLimitMb,
                  fileStructures: p.fileStructures || [],
                  testCases: p.testCases || [],
                  solutionReviews: [],
                } as Question;
              }

              // 기본값 (CODE_REVIEW)
              return {
                ...baseQuestion,
                type: QuestionType.CODE_REVIEW,
                solutionReviews: [],
              } as Question;
            });

            setQuestions(convertedQuestions);
          } else {
            // 취소 → 삭제하고 새로 만들기
            await deleteDraftExam();
          }
        }
      } catch (error) {
        console.error('Draft 존재 여부 확인 실패:', error);
      }
    };

    checkExistingDraft();
  }, [examId, draftId]);

  // 자동 저장 함수
  const autoSaveDraft = async () => {
    // 시험 이름이 없거나 날짜가 유효하지 않으면 저장하지 않음
    if (!examName.trim() || !startTime || !endTime) return;

    try {
      setIsAutoSaving(true);

      const requestData: CreateExamRequest = {
        examTitle: examName,
        startTime: toLocalDateTime(new Date(startTime)),
        endTime: toLocalDateTime(new Date(endTime)),
        problems: convertQuestionsToProblemRequests(questions),
      };

      await saveDraftExam(requestData);

      // 로컬 스토리지에도 저장
      const drafts: DraftTest[] = JSON.parse(localStorage.getItem("draftTests") || "[]");
      const id = currentDraftId || `draft-${Date.now()}`;

      const draftTest: DraftTest = {
        id,
        title: examName,
        startTime,
        endTime,
        questions,
        lastSaved: new Date().toISOString(),
      };

      const existingIndex = drafts.findIndex((d) => d.id === id);
      if (existingIndex >= 0) {
        drafts[existingIndex] = draftTest;
      } else {
        drafts.push(draftTest);
      }

      localStorage.setItem("draftTests", JSON.stringify(drafts));
      setCurrentDraftId(id);
      setLastSavedTime(new Date());
    } catch (error) {
      console.error('자동 저장 실패:', error);
    } finally {
      setIsAutoSaving(false);
    }
  };

  // 30초마다 자동 저장
  useEffect(() => {
    const interval = setInterval(() => {
      autoSaveDraft();
    }, 30000); // 30초

    return () => clearInterval(interval);
  }, [examName, startTime, endTime, questions, currentDraftId]);

  // 시간 표시 실시간 업데이트 (1초마다)
  useEffect(() => {
    if (!lastSavedTime) return;

    const interval = setInterval(() => {
      forceUpdate({});
    }, 1000);

    return () => clearInterval(interval);
  }, [lastSavedTime]);

  const handleAddQuestion = () => {
    // 현재 편집 중인 문제가 있으면 확인
    if (editingQuestion) {
      // 현재 편집 중인 문제가 비어있는지 확인
      const isEmpty =
        !editingQuestion.title &&
        !editingQuestion.description &&
        editingQuestion.solutionReviews.length === 0;

      if (isEmpty) {
        // 비어있으면 확인 없이 삭제하고 새 문제 추가
        setQuestions((prev) => prev.filter((q) => q.id !== editingQuestion.id));
      } else {
        const confirmed = confirm(
          "작성 중인 내용이 저장되지 않았습니다.\n삭제하고 새 문제를 추가하시겠습니까?"
        );
        if (!confirmed) return;
        // 확인 누르면 현재 문제 삭제
        setQuestions((prev) => prev.filter((q) => q.id !== editingQuestion.id));
      }
    }

    const newQuestion: Question = {
      id: Date.now(), // 더 안전한 ID 생성
      title: "",
      type: QuestionType.CODE_REVIEW,
      solutionReviews: [],
    };
    setQuestions((prev) => [...prev, newQuestion]);
    setEditingQuestion(newQuestion);
  };

  const handleSelectQuestion = (question: Question) => {
    // 현재 편집 중인 문제와 다른 문제를 선택하려 할 때 확인
    if (editingQuestion && editingQuestion.id !== question.id) {
      // 현재 편집 중인 문제가 비어있는지 확인
      const isEmpty =
        !editingQuestion.title &&
        !editingQuestion.description &&
        editingQuestion.solutionReviews.length === 0;

      if (isEmpty) {
        // 비어있으면 확인 없이 삭제하고 다른 문제로 이동
        setQuestions((prev) => prev.filter((q) => q.id !== editingQuestion.id));
        setEditingQuestion(question);
        return;
      }

      const confirmed = confirm(
        "작성 중인 내용이 저장되지 않았습니다.\n삭제하고 다른 문제로 이동하시겠습니까?"
      );
      if (!confirmed) return;
      // 확인 누르면 현재 문제 삭제
      setQuestions((prev) => prev.filter((q) => q.id !== editingQuestion.id));
    }

    setEditingQuestion(question);
  };

  const handleDeleteQuestion = (id: number) => {
    setQuestions(questions.filter((q) => q.id !== id));
    if (editingQuestion?.id === id) {
      setEditingQuestion(null);
    }
  };

  const handleSaveQuestion = (updatedQuestion: Question) => {
    setQuestions(
      questions.map((q) => (q.id === updatedQuestion.id ? updatedQuestion : q))
    );
    setEditingQuestion(null);
  };

  const handleCloseModal = () => {
    // QuestionEditor의 handleCancel을 통해 변경사항 체크 및 확인 처리
    if (questionEditorRef.current) {
      questionEditorRef.current.handleCancel();
    }
  };

  const handleActualClose = () => {
    // QuestionEditor의 onCancel이 호출하는 실제 닫기 함수
    if (!editingQuestion) return;

    // 빈 문제(새로 추가했지만 작성하지 않은 문제)인 경우에만 삭제
    const isEmpty =
      !editingQuestion.title &&
      !editingQuestion.description &&
      editingQuestion.solutionReviews.length === 0 &&
      (!editingQuestion.fileStructures || editingQuestion.fileStructures.length === 0);

    if (isEmpty) {
      // 빈 문제는 삭제
      setQuestions(questions.filter((q) => q.id !== editingQuestion.id));
    }
    // 기존 문제는 변경사항 무시하고 그냥 모달만 닫기

    setEditingQuestion(null);
  };

  const convertQuestionsToProblemRequests = (questions: Question[]): ProblemRequest[] => {
    return questions.map((q, index) => {
      // 문제 번호는 1부터 시작
      const problemNo = index + 1;

      // QuestionType을 API problemType으로 변환
      let problemType: 'ASSIGNMENT' | 'DEBUGGING' | 'CODE_REVIEW' | 'INTENT';
      switch (q.type) {
        case QuestionType.ASSIGNMENT:
          problemType = 'ASSIGNMENT';
          break;
        case QuestionType.DEBUG:
          problemType = 'DEBUGGING';
          break;
        case QuestionType.CODE_REVIEW:
          problemType = 'CODE_REVIEW';
          break;
        case QuestionType.INTENT:
          problemType = 'INTENT';
          break;
        default:
          problemType = 'CODE_REVIEW';
      }

      // CODE_REVIEW는 content와 answers 필요
      if (problemType === 'CODE_REVIEW') {
        return {
          problemNo,
          problemType,
          title: q.title,
          description: q.description,
          content: q.solutionCode || '',
          language: 'java',
          answers: q.solutionReviews.map((review, index) => ({
            answerNumber: index + 1,
            answer: review.content,
            startLine: review.startLine || 1,
            endLine: review.endLine || 1,
          })),
        };
      }

      // INTENT는 content와 answers 필요 (startLine/endLine 필수)
      if (problemType === 'INTENT') {
        return {
          problemNo,
          problemType,
          title: q.title,
          description: q.description,
          content: q.solutionCode || '',
          language: 'java',
          answers: q.solutionReviews.map((review, index) => ({
            questionNumber: index + 1,
            question: q.title,
            answer: review.content,
            startLine: review.startLine || 1,
            endLine: review.endLine || 1,
          })),
        };
      }

      // ASSIGNMENT는 fileStructures 필요
      if (problemType === 'ASSIGNMENT') {
        return {
          problemNo,
          problemType,
          title: q.title,
          description: q.description,
          language: q.language || 'java',
          fileStructures: q.fileStructures || [],
        };
      }

      // DEBUGGING
      return {
        problemNo,
        problemType,
        title: q.title,
        description: q.description,
        language: q.language || 'java',
        timeoutMs: q.timeoutMs || 3000,
        memoryLimitMb: q.memoryLimitMb || 256,
        fileStructures: q.fileStructures || [],
        testCases: q.testCases || [],
      };
    });
  };

  const handleSaveDraft = async () => {
    // 필수 입력값 검증
    if (!examName.trim()) {
      alert('시험 이름을 입력해주세요.');
      return;
    }
    if (!startTime || !endTime) {
      alert('시작 시간과 종료 시간을 입력해주세요.');
      return;
    }

    try {
      // API 요청 데이터 생성
      const requestData: CreateExamRequest = {
        examTitle: examName,
        startTime: toLocalDateTime(new Date(startTime)),
        endTime: toLocalDateTime(new Date(endTime)),
        problems: convertQuestionsToProblemRequests(questions),
      };

      // API 호출
      const response = await saveDraftExam(requestData);

      // 로컬 스토리지에도 저장 (기존 로직 유지)
      const drafts: DraftTest[] = JSON.parse(localStorage.getItem("draftTests") || "[]");
      const id = currentDraftId || `draft-${Date.now()}`;

      const draftTest: DraftTest = {
        id,
        title: examName,
        startTime,
        endTime,
        questions,
        lastSaved: new Date().toISOString(),
      };

      const existingIndex = drafts.findIndex((d) => d.id === id);
      if (existingIndex >= 0) {
        drafts[existingIndex] = draftTest;
      } else {
        drafts.push(draftTest);
      }

      localStorage.setItem("draftTests", JSON.stringify(drafts));
      setCurrentDraftId(id);

      alert(`임시저장되었습니다.`);
    } catch (error) {
      console.error('임시저장 실패:', error);
      alert('임시저장에 실패했습니다. 다시 시도해주세요.');
    }
  };

  const handleSubmit = async () => {
    try {
      // API 요청 데이터 생성
      const requestData: CreateExamRequest = {
        examTitle: examName,
        startTime: toLocalDateTime(new Date(startTime)),
        endTime: toLocalDateTime(new Date(endTime)),
        problems: convertQuestionsToProblemRequests(questions),
      };

      // publishExam이 내부에서 saveDraftExam을 먼저 호출함
      await publishExam(requestData);

      // 로컬 스토리지 임시저장 삭제
      if (currentDraftId) {
        const drafts: DraftTest[] = JSON.parse(localStorage.getItem("draftTests") || "[]");
        const filtered = drafts.filter((d) => d.id !== currentDraftId);
        localStorage.setItem("draftTests", JSON.stringify(filtered));
      }

      // prepared 탭 데이터 갱신
      await queryClient.invalidateQueries({ queryKey: ["exams", "prepared"] });

      alert(`시험이 생성되었습니다!\n시험 이름: ${examName}\n문제 수: ${questions.length}\n\n대시보드에서 응시자를 등록해주세요.`);
      router.push("/company/dashboard");
    } catch (error) {
      console.error('시험 생성 실패:', error);
      alert('시험 생성에 실패했습니다. 다시 시도해주세요.');
    }
  };

  // 마지막 저장 시간 포맷팅
  const formatLastSavedTime = () => {
    if (!lastSavedTime) return "";
    const now = new Date();
    const diff = Math.floor((now.getTime() - lastSavedTime.getTime()) / 1000);

    if (diff < 5) return "방금 전 저장됨";
    if (diff < 60) return `${diff}초 전 저장됨`;
    if (diff < 3600) return `${Math.floor(diff / 60)}분 전 저장됨`;
    return lastSavedTime.toLocaleTimeString('ko-KR', { hour: '2-digit', minute: '2-digit' }) + " 저장됨";
  };

  return (
    <div className="min-h-screen bg-gray-50">
      <main className="container mx-auto px-6 py-10 max-w-7xl">
        {/* 헤더 + 시험 정보 */}
        <div className="bg-white rounded-xl shadow-md p-6 mb-6">
          <div className="flex items-center justify-between mb-6">
            <div className="flex items-center gap-4">
              <h1 className="text-2xl font-bold text-gray-900">
                {examId ? "시험 수정하기" : "새 시험 만들기"}
              </h1>
              {/* 자동 저장 상태 표시 */}
              <div className="flex items-center gap-2 text-sm">
                {isAutoSaving ? (
                  <span className="text-blue-600 flex items-center gap-1">
                    <svg className="animate-spin h-4 w-4" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                      <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle>
                      <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                    </svg>
                    저장 중...
                  </span>
                ) : lastSavedTime ? (
                  <span className="text-gray-500">
                    {formatLastSavedTime()}
                  </span>
                ) : null}
              </div>
            </div>
            <button
              onClick={() => router.back()}
              className="px-4 py-2 text-gray-600 hover:text-gray-900 transition-colors"
            >
              취소
            </button>
          </div>

          <div className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                시험 이름
              </label>
              <input
                type="text"
                value={examName}
                onChange={(e) => setExamName(e.target.value)}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                placeholder="예) 2025 신입 개발자 역량 평가"
              />
            </div>
            <div className="grid grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  시작 시간
                </label>
                <input
                  type="datetime-local"
                  value={startTime}
                  onChange={(e) => setStartTime(e.target.value)}
                  onClick={(e) => {
                    const input = e.currentTarget;
                    if (input.showPicker) {
                      input.showPicker();
                    }
                  }}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent cursor-pointer"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  종료 시간
                </label>
                <input
                  type="datetime-local"
                  value={endTime}
                  onChange={(e) => setEndTime(e.target.value)}
                  onClick={(e) => {
                    const input = e.currentTarget;
                    if (input.showPicker) {
                      input.showPicker();
                    }
                  }}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent cursor-pointer"
                />
              </div>
            </div>
          </div>
        </div>

        {/* 문제 목록 */}
        <div className="bg-white rounded-xl shadow-md p-6 mb-6">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-lg font-bold text-gray-900">
              문제 목록 ({questions.length})
            </h2>
            <button
              onClick={handleAddQuestion}
              className="px-3 py-1.5 bg-blue-600 hover:bg-blue-700 text-white text-sm rounded-lg transition-colors"
            >
              + 추가
            </button>
          </div>
          <ul className="space-y-2 max-h-[300px] overflow-y-auto">
            {questions.map((q) => (
              <li
                key={q.id}
                className={`p-3 rounded-lg cursor-pointer transition-all border-2 ${
                  editingQuestion?.id === q.id
                    ? "bg-blue-50 border-blue-500"
                    : "bg-gray-50 hover:bg-gray-100 border-transparent"
                }`}
                onClick={() => handleSelectQuestion(q)}
              >
                <div className="flex items-start justify-between">
                  <div className="flex-1">
                    <div className="text-sm font-medium text-gray-900 mb-1">
                      {q.title || `문제 ${q.id}`}
                    </div>
                    <div className="flex items-center gap-2">
                      <span className="text-xs bg-purple-100 text-purple-800 px-2 py-0.5 rounded-full">
                        {q.type}
                      </span>
                    </div>
                  </div>
                  <button
                    onClick={(e) => {
                      e.stopPropagation();
                      handleDeleteQuestion(q.id);
                    }}
                    className="text-red-600 hover:text-red-800 text-sm"
                  >
                    삭제
                  </button>
                </div>
              </li>
            ))}
            {questions.length === 0 && (
              <div className="text-center py-8 text-gray-500 text-sm">
                문제를 추가하세요
              </div>
            )}
          </ul>
        </div>

        {/* 문제 편집 모달 */}
        <QuestionEditorModal
          isOpen={!!editingQuestion}
          onClose={handleCloseModal}
        >
          {editingQuestion && (
            <QuestionEditor
              ref={questionEditorRef}
              key={editingQuestion.id}
              question={editingQuestion}
              onSave={handleSaveQuestion}
              onCancel={handleActualClose}
            />
          )}
        </QuestionEditorModal>

        {/* 하단 액션 버튼 */}
        <div className="mt-6 flex justify-between">
          <button
            onClick={() => router.back()}
            className="px-6 py-2 border border-gray-300 text-gray-700 rounded-lg hover:bg-gray-50 transition-colors"
          >
            취소
          </button>
          <div className="flex space-x-3">
            <button
              onClick={handleSaveDraft}
              disabled={!examName}
              className={`px-6 py-2 rounded-lg transition-colors ${
                examName
                  ? "bg-yellow-600 hover:bg-yellow-700 text-white"
                  : "bg-gray-300 text-gray-500 cursor-not-allowed"
              }`}
            >
              임시저장
            </button>
            <button
              onClick={handleSubmit}
              disabled={!examName || questions.length === 0}
              className={`px-6 py-2 rounded-lg transition-colors ${
                examName && questions.length > 0
                  ? "bg-blue-600 hover:bg-blue-700 text-white"
                  : "bg-gray-300 text-gray-500 cursor-not-allowed"
              }`}
            >
              {examId ? "시험 수정 완료" : "시험 만들기"}
            </button>
          </div>
        </div>
      </main>
    </div>
  );
}

export default function CreateTestPage() {
  return (
    <Suspense fallback={<div className="flex items-center justify-center min-h-screen">로딩 중...</div>}>
      <CreateTestPageContent />
    </Suspense>
  );
}
