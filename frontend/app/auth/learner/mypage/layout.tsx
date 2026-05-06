// import LearnerMyPageSidebar from "@/features/auth/components/LearnerMyPageSidebar";
import React from "react";

export default function MyPageLayout({
    children,
}: {
    children: React.ReactNode;
}) {
    return (
        <div className="flex h-full">
            {/* <LearnerMyPageSidebar /> */}
            <main className="flex-1 p-4">
                {children} {/* 이 부분이 실제 페이지 내용으로 교체됩니다. */}
            </main>
        </div>
    );
}
