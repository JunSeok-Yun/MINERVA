"use client";

import { useState, useRef } from "react";
import { Candidate } from "./types";

interface CandidateSectionProps {
  candidates: Candidate[];
  onCandidatesChange: (candidates: Candidate[]) => void;
  readOnly?: boolean;
}

export default function CandidateSection({
  candidates,
  onCandidatesChange,
  readOnly = false,
}: CandidateSectionProps) {
  const [uploadError, setUploadError] = useState<string | null>(null);
  const fileInputRef = useRef<HTMLInputElement>(null);

  // 응시자 삭제
  const handleRemoveCandidate = (id: string) => {
    onCandidatesChange(candidates.filter((c) => c.id !== id));
  };

  // CSV/Excel 파일 업로드
  const handleFileUpload = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    setUploadError(null);

    // 기존 응시자가 있는 경우 확인
    if (candidates.length > 0) {
      const confirmed = confirm(
        `현재 ${candidates.length}명의 응시자가 등록되어 있습니다.\n새 파일을 업로드하면 기존 응시자가 모두 삭제됩니다.\n계속하시겠습니까?`
      );
      if (!confirmed) {
        // 파일 입력 초기화
        if (fileInputRef.current) {
          fileInputRef.current.value = "";
        }
        return;
      }
    }

    const reader = new FileReader();
    reader.onload = (event) => {
      try {
        const text = event.target?.result as string;
        const lines = text.split("\n").filter((line) => line.trim());

        if (lines.length === 0) {
          setUploadError("파일이 비어있습니다.");
          return;
        }

        // 첫 번째 줄이 헤더인지 확인 (name, email 등 포함)
        const hasHeader = lines[0].toLowerCase().includes("name") ||
                         lines[0].toLowerCase().includes("이름");

        const dataLines = hasHeader ? lines.slice(1) : lines;
        const newCandidates: Candidate[] = [];
        const errors: string[] = [];

        dataLines.forEach((line, index) => {
          const lineNumber = hasHeader ? index + 2 : index + 1;

          // CSV 파싱 (쉼표 또는 탭으로 구분)
          const parts = line.split(/,|\t/).map((p) => p.trim().replace(/^"|"$/g, ""));

          if (parts.length < 2) {
            errors.push(`${lineNumber}번째 줄: 이름과 이메일이 필요합니다.`);
            return;
          }

          const [candidateName, candidateEmail] = parts;

          if (!candidateName || !candidateEmail) {
            errors.push(`${lineNumber}번째 줄: 이름 또는 이메일이 비어있습니다.`);
            return;
          }

          // 이메일 중복 체크 (CSV 파일 내에서만)
          if (newCandidates.some((c) => c.email === candidateEmail)) {
            errors.push(`${lineNumber}번째 줄: 중복된 이메일 (${candidateEmail})`);
            return;
          }

          newCandidates.push({
            id: `candidate-${Date.now()}-${index}`,
            name: candidateName,
            email: candidateEmail,
            error: ""
          });
        });

        if (errors.length > 0) {
          setUploadError(`업로드 중 오류 발생:\n${errors.slice(0, 5).join("\n")}${
            errors.length > 5 ? `\n... 외 ${errors.length - 5}개` : ""
          }`);
        }

        if (newCandidates.length > 0) {
          onCandidatesChange(newCandidates);
          alert(`${newCandidates.length}명의 응시자가 등록되었습니다.`);
        }

        // 파일 입력 초기화
        if (fileInputRef.current) {
          fileInputRef.current.value = "";
        }
      } catch (error) {
        setUploadError("파일을 읽는 중 오류가 발생했습니다.");
        console.error(error);
      }
    };

    reader.readAsText(file);
  };

  // CSV 템플릿 다운로드
  const handleDownloadTemplate = () => {
    const csvContent = "이름,이메일\n홍길동,hong@example.com\n김철수,kim@example.com";
    const blob = new Blob(["\uFEFF" + csvContent], { type: "text/csv;charset=utf-8;" });
    const link = document.createElement("a");
    const url = URL.createObjectURL(blob);
    link.setAttribute("href", url);
    link.setAttribute("download", "응시자_템플릿.csv");
    link.click();
    URL.revokeObjectURL(url);
  };

  return (
    <div className="bg-white rounded-xl shadow-md p-6 mb-6">
      <div className="flex items-center justify-between mb-4">
        <h2 className="text-lg font-bold text-gray-900">
          응시자 목록 ({candidates.length}명)
        </h2>
        {!readOnly && (
          <button
            onClick={handleDownloadTemplate}
            className="text-sm text-blue-600 hover:text-blue-700 underline"
          >
            CSV 템플릿 다운로드
          </button>
        )}
      </div>

      {/* 파일 업로드 영역 - readOnly일 때 숨김 */}
      {!readOnly && (
        <div className="mb-4 p-6 border-2 border-dashed border-gray-300 rounded-lg hover:border-blue-400 transition-colors">
          <div className="flex flex-col items-center justify-center gap-3">
            <div className="text-center">
              <p className="text-sm font-medium text-gray-700 mb-1">
                CSV 파일 업로드
              </p>
              <p className="text-xs text-gray-500">
                이름, 이메일 형식의 CSV 파일을 업로드하세요
              </p>
            </div>
            <label className="px-6 py-2.5 bg-blue-600 hover:bg-blue-700 text-white text-sm font-medium rounded-lg cursor-pointer transition-colors">
              📁 파일 선택
              <input
                ref={fileInputRef}
                type="file"
                accept=".csv"
                onChange={handleFileUpload}
                className="hidden"
              />
            </label>
          </div>
          {uploadError && (
            <div className="mt-3 p-3 bg-red-50 border border-red-200 rounded-lg">
              <p className="text-xs text-red-700 whitespace-pre-line">{uploadError}</p>
            </div>
          )}
        </div>
      )}

      {/* 응시자 목록 */}
      {candidates.length === 0 ? (
        <div className="text-center py-8 text-gray-500 text-sm border border-dashed border-gray-300 rounded-lg">
          <p>등록된 응시자가 없습니다.</p>
          {!readOnly && <p className="text-xs mt-1">CSV 파일을 업로드하세요.</p>}
        </div>
      ) : (
        <div className="border border-gray-200 rounded-lg overflow-hidden">
          <div className="max-h-[300px] overflow-y-auto">
            <table className="w-full text-sm">
              <thead className="bg-gray-50 sticky top-0">
                <tr>
                  <th className="px-4 py-3 text-left font-medium text-gray-700 w-12">
                    #
                  </th>
                  <th className="px-4 py-3 text-left font-medium text-gray-700">
                    이름
                  </th>
                  <th className="px-4 py-3 text-left font-medium text-gray-700">
                    이메일
                  </th>
                  {!readOnly && (
                    <th className="px-4 py-3 text-center font-medium text-gray-700 w-20">
                      삭제
                    </th>
                  )}
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-200">
                {candidates.map((candidate, index) => (
                  <tr key={candidate.id || `candidate-${index}`} className="hover:bg-gray-50">
                    <td className="px-4 py-3 text-gray-600">{index + 1}</td>
                    <td className="px-4 py-3 text-gray-900">{candidate.name}</td>
                    <td className="px-4 py-3 text-gray-600">
                      <div className="flex items-center text-sm">
                        <span className="flex-1 truncate">{candidate.email}</span>
                        {candidate.error && (
                          <span className="ml-3 text-xs text-red-600 whitespace-nowrap">
                            {candidate.error}
                          </span>
                        )}
                      </div>
                    </td>
                    {!readOnly && (
                      <td className="px-4 py-3 text-center">
                        <button
                          onClick={() => handleRemoveCandidate(candidate.id)}
                          className="text-red-600 hover:text-red-800 transition-colors"
                        >
                          ✕
                        </button>
                      </td>
                    )}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
