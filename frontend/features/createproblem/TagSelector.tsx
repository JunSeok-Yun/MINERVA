"use client";

import React from "react";

interface TagSelectorProps {
    availableTags: string[];
    selectedTags: string[];
    onToggle: (tag: string) => void;
}

export default function TagSelector({
    availableTags,
    selectedTags,
    onToggle,
}: TagSelectorProps) {
    return (
        <div>
            <label className="block text-sm font-medium mb-2">
                태그 선택 (중복 가능)
            </label>
            <div className="flex flex-wrap gap-2">
                {availableTags.map((tag) => (
                    <label
                        key={tag}
                        className="flex items-center space-x-2 px-4 py-2 border rounded-lg cursor-pointer hover:bg-gray-50"
                    >
                        <input
                            type="checkbox"
                            checked={selectedTags.includes(tag)}
                            onChange={() => onToggle(tag)}
                            className="w-4 h-4 text-blue-600 rounded focus:ring-2 focus:ring-blue-500"
                        />
                        <span className="text-sm">{tag}</span>
                    </label>
                ))}
            </div>
        </div>
    );
}
