import GradingPage from "@/features/evaluate/components/GradingPage";

export default function Page({
  params
}: {
  params: Promise<{ testId: string; candidateId: string }>
}) {
  return <GradingPage params={params} />;
}
