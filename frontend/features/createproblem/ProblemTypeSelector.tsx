"use client";

import React from "react";

interface ProblemTypeSelectorProps {
    problemTypes: string[];
    selectedType: string;
    onChange: (type: string) => void;
}

export default function ProblemTypeSelector({
    problemTypes,
    selectedType,
    onChange,
}: ProblemTypeSelectorProps) {
    return (
        <div>
            <label className="block text-sm font-medium mb-2">
                문제 유형 <span className="text-red-500">*</span>
            </label>
            <select
                value={selectedType}
                onChange={(e) => onChange(e.target.value)}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            >
                <option value="">선택하세요</option>
                {problemTypes.map((type) => (
                    <option key={type} value={type}>
                        {type}
                    </option>
                ))}
            </select>
        </div>
    );
}
