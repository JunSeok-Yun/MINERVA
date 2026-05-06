"use client";

import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
} from "recharts";
import { ScoreDistribution } from "../types/evaluateTypes";

interface ScoreDistributionChartProps {
  scoreDistribution: ScoreDistribution;
}

export default function ScoreDistributionChart({
  scoreDistribution,
}: ScoreDistributionChartProps) {
  const data = scoreDistribution.labels.map((label, index) => ({
    range: label,
    count: scoreDistribution.data[index],
  }));

  return (
    <ResponsiveContainer width="100%" height="100%">
      <BarChart data={data}>
        <CartesianGrid strokeDasharray="3 3" />
        <XAxis dataKey="range" />
        <YAxis tickFormatter={(value) => `${value}명`} />
        <Tooltip />
        <Bar dataKey="count" fill="#60A5FA" radius={[4, 4, 0, 0]} />
      </BarChart>
    </ResponsiveContainer>
  );
}
