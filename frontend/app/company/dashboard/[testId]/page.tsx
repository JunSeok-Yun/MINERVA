import TestDetailPage from "@/features/evaluate/components/TestDetailPage";

export default function Page({ params }: { params: Promise<{ testId: string }> }) {
  return <TestDetailPage params={params} />;
}
