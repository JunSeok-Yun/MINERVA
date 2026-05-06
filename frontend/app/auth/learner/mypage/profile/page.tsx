"use client";

import React, { useEffect } from "react";
import { useRouter } from "next/navigation";
import { useAuthStore } from "@/features/auth/stores/useAuthStore";

export default function MyPage() {
    const { user, logout } = useAuthStore();
    const router = useRouter();

    useEffect(() => {
        if (user && user.role !== "LEARNER") {
            alert("학습자가 아닙니다. 로그아웃됩니다.");
            logout();
            router.push("/");
        }
    }, [user, logout, router]);

    return (
        <div className="flex items-center justify-center min-h-screen bg-gray-50">
            <div className="max-w-xl w-full mx-4 h-[66vh] bg-white p-8 rounded-lg shadow-2xl flex flex-col ">
                <h1 className="text-3xl font-bold text-gray-800 mb-8 text-center">
                    내 프로필
                </h1>

                {user ? (
                    <div className="space-y-6">
                        <div>
                            <label className="block text-sm font-medium text-gray-500 mb-1">
                                사용자 이름
                            </label>
                            <p className="text-lg text-gray-900">
                                {user.username}
                            </p>
                        </div>
                        <div>
                            <label className="block text-sm font-medium text-gray-500 mb-1">
                                이메일
                            </label>
                            <p className="text-lg text-gray-900">
                                {user.email}
                            </p>
                        </div>
                        <div>
                            <label className="block text-sm font-medium text-gray-500 mb-1">
                                역할
                            </label>
                            <p className="text-lg text-gray-900">학습자</p>
                        </div>
                    </div>
                ) : (
                    <p>사용자 정보를 불러오는 중입니다.</p>
                )}
            </div>
        </div>
    );
}