import CompanyHeader from "@/components/companyHeader/CompanyHeader";

interface CompanyLayoutProps {
  children: React.ReactNode;
}

export default function CompanyLayout({
  children,
}: CompanyLayoutProps) {
  return (
    <div className="flex flex-col h-screen">
      <CompanyHeader />
      <div className="flex-1 overflow-auto">
        {children}
      </div>
    </div>
  );
}
