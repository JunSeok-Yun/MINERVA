"use client";

import React from "react";

interface ProblemModeSelectorProps {
    mode: "normal" | "exam";
    onChange: (mode: "normal" | "exam") => void;
}

export default function ProblemModeSelector({
    mode,
    onChange,
}: ProblemModeSelectorProps) {
    return (
        <div>
            <label className="block text-sm font-medium mb-2">
                문제 모드 <span className="text-red-500">*</span>
            </label>
            <div className="flex gap-4">
                <label className="flex items-center space-x-2 cursor-pointer">
                    <input
                        type="radio"
                        value="normal"
                        checked={mode === "normal"}
                        onChange={(e) =>
                            onChange(e.target.value as "normal" | "exam")
                        }
                        className="w-4 h-4 text-blue-600 focus:ring-2 focus:ring-blue-500"
                    />
                    <span>일반 모드</span>
                </label>
                <label className="flex items-center space-x-2 cursor-pointer">
                    <input
                        type="radio"
                        value="exam"
                        checked={mode === "exam"}
                        onChange={(e) =>
                            onChange(e.target.value as "normal" | "exam")
                        }
                        className="w-4 h-4 text-blue-600 focus:ring-2 focus:ring-blue-500"
                    />
                    <span>시험 모드</span>
                </label>
            </div>
        </div>
    );
}
