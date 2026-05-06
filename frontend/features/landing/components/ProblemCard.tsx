"use client";

import Link from "next/link";

interface ProblemCardProps {
  title: string;
  description: string;
  bgColor: string;
  route: string;
}

export function ProblemCard({ title, description, bgColor, route }: ProblemCardProps) {
  return (
    <Link href={route} className="h-full">
      <div
        className="h-full rounded-2xl p-6 lg:p-8 flex flex-col justify-center transition-all duration-300 hover:scale-105 hover:shadow-2xl cursor-pointer"
        style={{ backgroundColor: bgColor }}
      >
        {/* Content */}
        <div>
          <h3 className="text-3xl lg:text-4xl xl:text-5xl font-bold text-white mb-3 font-mono">
            {title}
          </h3>
          <p className="text-sm lg:text-base text-white/80 font-sans">
            {description}
          </p>
        </div>
      </div>
    </Link>
  );
}
