import { useState } from "react";
import { useQuery } from "@tanstack/react-query";
import { getMyProblems } from "../api/myProblemsApi";

export function useMyProblems() {
  const [page, setPage] = useState(0);
  const [size] = useState(10);

  const { data, isLoading, error, refetch } = useQuery({
    queryKey: ["myProblems", page, size],
    queryFn: () => getMyProblems(page, size),
  });

  const goToPage = (pageNumber: number) => {
    setPage(pageNumber);
  };

  const nextPage = () => {
    if (data?.hasNext) {
      setPage((prev) => prev + 1);
    }
  };

  const prevPage = () => {
    if (data?.hasPrevious) {
      setPage((prev) => prev - 1);
    }
  };

  return {
    problems: data?.contents || [],
    pagination: {
      currentPage: data?.currentPage ?? 0,
      totalPages: data?.totalPages ?? 0,
      totalElements: data?.totalElements ?? 0,
      size: data?.size ?? size,
      hasNext: data?.hasNext ?? false,
      hasPrevious: data?.hasPrevious ?? false,
    },
    isLoading,
    error,
    goToPage,
    nextPage,
    prevPage,
    refetch,
  };
}
