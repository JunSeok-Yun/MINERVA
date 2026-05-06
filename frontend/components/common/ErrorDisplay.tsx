interface ErrorDisplayProps {
  error: Error;
}

export function ErrorDisplay({ error }: ErrorDisplayProps) {
  return (
    <div className="flex flex-col items-center justify-center py-10">
      <img src="/Error.png" alt="Error" className="w-64 h-64 mb-4" />
      <div>에러 발생: {error.message}</div>
    </div>
  );
}
