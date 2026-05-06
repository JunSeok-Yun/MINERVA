"use client";

import Link from "next/link";
import Image from "next/image";
import LoginButton from "../practiceHeader/LoginButton";
import { useRouter } from "next/navigation";
import { useAuthStore } from "@/features/auth/stores/useAuthStore";

export default function CandidateHeader() {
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
          <Link href="/auth/candidate" className="flex items-center">
            <Image
              src="/LOGO_exam.png"
              alt="Minerva Logo"
              width={120}
              height={40}
              priority
              className="object-contain"
              unoptimized={true} // 투명 배경 제거 막기위해
            />
          </Link>

          {/* 오른쪽: 네비게이션 */}
          <div className="flex items-center gap-4">


            {!isLoggedIn ? (
              <></>
            ) : (
              <button
                onClick={handleLogout}
                className="cursor-pointer transition-colors link-underline font-inter "
              >
                미네르바로 돌아가기
              </button>
            )}
          </div>
        </div>
      </div>
    </header>
  );
}
