"use client";

import { Plus } from "lucide-react";
import { useRouter } from "next/navigation";
import Link from "next/link";
import Image from "next/image";
import { useAuthStore } from "@/features/auth/stores/useAuthStore";

export default function CompanyHeader() {
  const router = useRouter();
  const { isLoggedIn, logout } = useAuthStore();

  const handleLogout = () => {
    logout();
    // console.log("Zustand 스토어 상태 확인:", useAuthStore.getState());
    router.push("/");
  };
  return (
    <header className="bg-white/60 backdrop-blur-md border-b border-border/30">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex justify-between items-center h-16">
          {/* 왼쪽: 로고 */}
          <Link href="/company/dashboard" className="flex items-center">
            <Image
              src="/LOGO.png"
              alt="Minerva Logo"
              width={120}
              height={40}
              priority
              className="object-contain"
              unoptimized={true} // 투명 배경 제거 막기위해
            />
          </Link>

          {/* 오른쪽: 버튼들 */}
          <div className="flex items-center gap-4">
            <button
              onClick={() => router.push("/company/dashboard/create")}
              className="bg-blue-600 hover:bg-blue-700 text-white font-bold py-2 px-4 rounded-lg flex items-center transition-colors duration-300 shadow-sm hover:shadow-md"
            >
              <Plus className="mr-2 h-5 w-5" />
              새로운 시험 만들기
            </button>

            {!isLoggedIn ? (
              <></>
            ) : (
              <button
                onClick={handleLogout}
                className="cursor-pointer transition-colors link-underline font-inter "
              >
                logout
              </button>
            )}

          </div>
        </div>
      </div>
    </header>
  );
}
