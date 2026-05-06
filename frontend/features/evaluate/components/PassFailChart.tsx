"use client";

import { PieChart, Pie, Cell, ResponsiveContainer, Legend, Tooltip } from "recharts";

interface PassFailChartProps {
  passCount: number;
  failCount: number;
  labels?: { pass: string; fail: string };
}

export default function PassFailChart({
  passCount,
  failCount,
  labels = { pass: "정답", fail: "오답" },
}: PassFailChartProps) {
  const data = [
    { name: labels.pass, value: passCount },
    { name: labels.fail, value: failCount },
  ];

  const COLORS = ["#34D399", "#F87171"];

  return (
    <div className="w-full h-full outline-none">
      <ResponsiveContainer width="100%" height="100%">
        <PieChart>
          <Pie
            data={data}
            cx="50%"
            cy="50%"
            labelLine={false}
            outerRadius={70}
            fill="#8884d8"
            dataKey="value"
          >
            {data.map((entry, index) => (
              <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
            ))}
          </Pie>
          <Tooltip />
          <Legend
            verticalAlign="bottom"
            height={36}
            wrapperStyle={{ paddingTop: "20px" }}
          />
        </PieChart>
      </ResponsiveContainer>
    </div>
  );
}
