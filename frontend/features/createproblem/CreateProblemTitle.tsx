"use client";

import React from "react";

interface CreateProblemTitleProps {
    label: string;
    title: string;
    setTitle: (title: string) => void;
    placeholder?: string;
}

export default function CreateProblemTitle({
    label,
    title,
    setTitle,
    placeholder="문제 제목을 입력하세요"
}: CreateProblemTitleProps) {
    return (
        <div>
            <label className="block text-sm font-medium mb-2">
                {label} <span className="text-red-500">*</span>
            </label>
            <input
                type="text"
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                placeholder={placeholder}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            />
        </div>
    );
}
