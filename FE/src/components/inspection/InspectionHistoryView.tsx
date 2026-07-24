import React from 'react';
import { InspectionItem } from '../../types';

interface Props {
  inspections: InspectionItem[];
}

export default function InspectionHistoryView({ inspections }: Props) {
  return (
    <section className="max-w-6xl mx-auto py-12 px-4">
      <h2 className="text-2xl font-semibold mb-4">Inspection History</h2>
      <div className="space-y-3">
        {inspections.map((it) => (
          <div key={it.id} className="bg-white rounded shadow p-3 flex items-center gap-4">
            <img src={it.thumbnail} alt={it.bikeModel} className="w-16 h-12 object-cover rounded" />
            <div>
              <div className="font-medium">{it.bikeModel}</div>
              <div className="text-xs text-slate-500">{it.brand} · {it.dateSubmitted} · {it.status}</div>
            </div>
          </div>
        ))}
      </div>
    </section>
  );
}
