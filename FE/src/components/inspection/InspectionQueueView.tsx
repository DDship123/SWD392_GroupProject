import React, { useState } from 'react';
import { InspectionItem } from '../../types';
import { Search, Sliders, Play, AlertOctagon, CheckCircle2, ChevronLeft, ChevronRight, Activity, Clock, BadgeCheck, FileCheck } from 'lucide-react';
import { motion } from 'motion/react';

interface InspectionQueueViewProps {
  queue: InspectionItem[];
  onReviewItem: (item: InspectionItem) => void;
}

export default function InspectionQueueView({ queue, onReviewItem }: InspectionQueueViewProps) {
  const [searchTerm, setSearchTerm] = useState('');
  const [statusFilter, setStatusFilter] = useState<string>('All');

  const filteredQueue = queue.filter((item) => {
    const matchesSearch =
      item.bikeModel.toLowerCase().includes(searchTerm.toLowerCase()) ||
      item.seller.toLowerCase().includes(searchTerm.toLowerCase());

    const matchesStatus = statusFilter === 'All' || item.status === statusFilter;

    return matchesSearch && matchesStatus;
  });

  return (
    <div className="bg-slate-50 min-h-screen py-10 font-sans">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        
        {/* Header Title with Subtitle */}
        <div className="mb-8 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
          <div>
            <h1 className="text-2xl font-display font-bold text-slate-900 flex items-center gap-2">
              <Activity className="w-6 h-6 text-orange-500" />
              <span>Inspection Lab Workflow</span>
            </h1>
            <p className="text-xs text-slate-500 mt-0.5">Physical laboratory queue, structural diagnostics and alignment validation</p>
          </div>
          
          <div className="flex gap-2">
            <span className="text-xs font-mono bg-white border border-slate-200 text-slate-600 px-3 py-1.5 rounded-lg font-semibold flex items-center gap-1.5 shadow-xs">Live</span>
          </div>
        </div>

        <div className="grid grid-cols-1 gap-4">
          {filteredQueue.map((it) => (
            <div key={it.id} className="bg-white rounded-2xl border border-slate-200 p-4 flex items-center justify-between">
              <div>
                <div className="font-semibold">{it.bikeModel}</div>
                <div className="text-xs text-slate-500">{it.seller} • {it.dateSubmitted}</div>
              </div>
              <div>
                <button onClick={() => onReviewItem(it)} className="px-3 py-1 bg-orange-500 text-white rounded-xl">Review</button>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
