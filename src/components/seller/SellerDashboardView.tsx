import React from 'react';
import { Bike, ListingDraft } from '../../types';
import { LayoutDashboard, Award, Sliders, Play, AlertCircle, Trash2, CheckCircle2, DollarSign, Eye, ShieldAlert, ArrowUpRight, Plus, RefreshCw } from 'lucide-react';
import { motion } from 'motion/react';

interface SellerDashboardViewProps {
  bikes: Bike[];
  drafts: ListingDraft[];
  onSelectBike: (bike: Bike) => void;
  onEditDraft: (draft: ListingDraft) => void;
  onDeleteDraft: (draftId: string) => void;
  onNavigateToPost: () => void;
}

export default function SellerDashboardView({
  bikes,
  drafts,
  onSelectBike,
  onEditDraft,
  onDeleteDraft,
  onNavigateToPost,
}: SellerDashboardViewProps) {
  
  // Calculate stats for My Dashboard summary cards
  const totalProfits = 11500; // Specialized / Madone sells summary
  const trafficEstimate = 2840;

  return (
    <div className="bg-slate-50 min-h-screen py-10 font-sans">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        
          {/* Header summary matches Screen 6 */}
          <div className="mb-8 flex flex-col md:flex-row md:items-center md:justify-between gap-4">
            <div>
              <h1 className="text-2xl font-display font-bold text-slate-900">My Bike Listings Dashboard</h1>
              <p className="text-xs text-slate-500 mt-0.5">Control active marketplace sales, inspect live lab certificates and complete logs</p>
            </div>

            <button
              onClick={onNavigateToPost}
              className="px-4 py-2 bg-orange-500 text-white rounded-xl"
            >
              Post New Listing
            </button>
          </div>

          <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
            <div className="lg:col-span-2 bg-white rounded-2xl border border-slate-200 p-6 shadow-sm">
              <h3 className="font-display font-bold text-base text-slate-900 mb-4">My Active Listings</h3>
              <div className="grid grid-cols-1 gap-3">
                {bikes.map((b) => (
                  <div key={b.id} className="flex items-center justify-between border-b border-slate-100 py-3">
                    <div className="flex items-center gap-3">
                      <div className="w-12 h-8 rounded overflow-hidden bg-slate-100">
                        <img src={b.image} alt="" className="w-full h-full object-cover" />
                      </div>
                      <div>
                        <div className="font-bold text-sm">{b.name}</div>
                        <div className="text-xs text-slate-500">{b.brand}</div>
                      </div>
                    </div>
                    <div className="text-right">
                      <div className="font-bold">${b.price.toLocaleString()}</div>
                    </div>
                  </div>
                ))}
              </div>
            </div>

            <div className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm">
              <h3 className="font-display font-bold text-base text-slate-900 mb-4">Drafts</h3>
              <div className="space-y-3 text-sm text-slate-700">
                {drafts.map((d) => (
                  <div key={d.id} className="flex items-center justify-between">
                    <div>
                      <div className="font-semibold">{d.name}</div>
                      <div className="text-xs text-slate-400">Progress: {d.completionPercentage}% • Step {d.step}</div>
                    </div>
                    <div className="flex gap-2">
                      <button onClick={() => onEditDraft(d)} className="text-xs bg-slate-100 px-3 py-1 rounded">Edit</button>
                      <button onClick={() => onDeleteDraft(d.id)} className="text-xs bg-red-50 px-3 py-1 rounded">Delete</button>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          </div>
      </div>
    </div>
  );
}
