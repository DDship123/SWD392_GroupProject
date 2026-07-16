import React from 'react';
import { SystemActivity } from '../../types';

interface Props {
  activities: SystemActivity[];
}

export default function ReportsView({ activities }: Props) {
  return (
    <section className="max-w-6xl mx-auto py-12 px-4">
      <h2 className="text-2xl font-semibold mb-4">Reports</h2>
      <div className="bg-white rounded shadow p-4">
        <p className="text-sm text-slate-500">Platform activity summary (placeholder)</p>
        <ul className="mt-3 space-y-2 text-sm">
          {activities.slice(0, 5).map((a) => (
            <li key={a.id} className="flex justify-between">
              <span>{a.userName} · {a.action}</span>
              <span className="text-slate-400 text-xs">{a.time}</span>
            </li>
          ))}
        </ul>
      </div>
    </section>
  );
}
