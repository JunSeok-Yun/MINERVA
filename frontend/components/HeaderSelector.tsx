// 헤더 셀렉터, 클라이언트 컴포넌트라 따로 구분.
"use client";

import { usePathname } from "next/navigation";
import PracticeHeader from "@/components/practiceHeader/PracticeHeader";
import CandidateHeader from "./CandidateHeader/CandidateHeader";
import CompanyHeader from "./companyHeader/CompanyHeader";
import Exam from "@/features/candidate/exam/components/Exam";

export default function HeaderSelector() {
  const pathname = usePathname();
  const pathSegments = pathname.split("/").filter(Boolean);

  // 로그인페이지 체크
  const isInLogin = pathSegments.includes("login");

  // 랜딩페이지 체크
  const isLanding = pathname === "/";

  // 기업 회원 체크
  const isCompany = pathSegments.includes("company");

  // 연습모드-풀이페이지 체크
  const isSolvingMode = pathSegments.includes("solving");

  // 시험모드-체크
  const isCandidate = pathSegments.includes("candidate");

  // 시험모드-풀이페이지
  const isCandidateExam = pathSegments.includes("exam");

  // 응시자 모드면 시험헤더
  if (isCandidate) {
    if (isInLogin) {
      return <PracticeHeader />;
    }

    if (isCandidateExam) {
      return null;
    }

    return <CandidateHeader />;
  }

  // 기업페이지면 기업 헤더
  if (isCompany) {
    if (isInLogin) {
      return <PracticeHeader />;
    }
    return <CompanyHeader />;

    // 기업페이지인데 로그인이면 그냥 일반 헤더
  }

  // 기업페이지 또는 연습모드-풀이, 시험모드-풀이면 헤더 없음
  if (isSolvingMode || isCompany) {
    return null;
  }

  return <PracticeHeader />;
}
