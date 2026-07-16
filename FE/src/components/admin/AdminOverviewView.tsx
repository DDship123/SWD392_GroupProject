import React, { useState } from 'react';
import { SystemActivity, PlatformKPI } from '../../types';
import { Sliders, CheckCircle2, ChevronLeft, ChevronRight, Activity, TrendingUp, AlertTriangle, ShieldCheck, Download, RefreshCw, BarChart2, DollarSign } from 'lucide-react';
import { motion } from 'motion/react';

interface AdminOverviewViewProps {
  kpis: PlatformKPI;
  activities: SystemActivity[];
  onActionComplete: (activityId: string, status: 'Approved' | 'Rejected') => void;
}

export default function AdminOverviewView({ kpis, activities, onActionComplete }: AdminOverviewViewProps) {
  const [syncedState, setSyncedState] = useState(false);

  const handleSync = () => {
    setSyncedState(true);
    setTimeout(() => setSyncedState(false), 1500);
  };

  return (
    <div className="bg-slate-50 min-h-screen py-10 font-sans">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        
        {/* Header Block with Actions */}
        <div className="mb-8 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
          <div>
            <h1 className="text-2xl font-display font-bold text-slate-900">System Overview Dashboard</h1>
            <p className="text-xs text-slate-500 mt-0.5">Real-time platform transaction status, trust safety controls and metrics logs</p>
          </div>

          <div className="flex items-center gap-2">
            <button
              onClick={handleSync}
              className="flex items-center gap-1.5 px-4 py-2 bg-white hover:bg-slate-50 border border-slate-200 text-slate-700 hover:text-slate-900 font-semibold text-xs rounded-xl cursor-pointer transition-all shadow-xs"
            >
              <RefreshCw className={`w-3.5 h-3.5 text-slate-500 ${syncedState ? 'animate-spin' : ''}`} />
              <span>{syncedState ? 'Syncing...' : 'Sync Data'}</span>
            </button>
            <button
              onClick={() => alert('Report generated and downloaded locally.')}
              className="flex items-center gap-1.5 px-4 py-2 bg-slate-900 hover:bg-slate-800 text-white font-semibold text-xs rounded-xl cursor-pointer transition-all shadow-sm"
            >
              <Download className="w-3.5 h-3.5" />
              <span>Export Reports</span>
            </button>
          </div>
        </div>

        {/* BENTO GRID: Platform KPIs matches Screen 4 */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
          
          {/* KPI 1: Active Listings */}
          <div className="bg-white rounded-2xl border border-slate-200 p-6 shadow-xs flex flex-col justify-between h-[155px]">
            <div className="flex items-center justify-between">
              <span className="text-[10px] font-bold tracking-wider font-mono text-slate-400 uppercase">ACTIVE LISTINGS</span>
              <span className="text-emerald-600 bg-emerald-50 text-[10px] font-mono font-bold px-2 py-0.5 rounded-full flex items-center gap-0.5">
                <TrendingUp className="w-2.5 h-2.5" />
                +{kpis.changeActive}%
              </span>
            </div>
            <div>
              <p className="text-3xl font-display font-extrabold text-slate-900">{kpis.activeListings.toLocaleString()}</p>
              <p className="text-[10.5px] text-slate-400 mt-0.5">Bikes listed globally on the marketplace index</p>
            </div>
          </div>

          {/* KPI 2: Monthly Transactions */}
          <div className="bg-white rounded-2xl border border-slate-200 p-6 shadow-xs flex flex-col justify-between h-[155px]">
            <div className="flex items-center justify-between">
              <span className="text-[10px] font-bold tracking-wider font-mono text-slate-400 uppercase">MONTHLY VOLUMES</span>
              <span className="text-emerald-600 bg-emerald-50 text-[10px] font-mono font-bold px-2 py-0.5 rounded-full flex items-center gap-0.5">
                <TrendingUp className="w-2.5 h-2.5" />
                +{kpis.changeTransactions}%
              </span>
            </div>
            <div>
              <p className="text-3xl font-display font-extrabold text-slate-900">{kpis.monthlyTransactions}</p>
              <p className="text-[10.5px] text-slate-400 mt-0.5">Secure Escrow transactions cleared this month</p>
            </div>
          </div>

          {/* KPI 3: Flagged Warnings */}
          <div className="bg-white rounded-2xl border border-slate-200 p-6 shadow-xs flex flex-col justify-between h-[155px]">
            <div className="flex items-center justify-between">
              <span className="text-[10px] font-bold tracking-wider font-mono text-slate-400 uppercase">FLAGGED ACCOUNTS</span>
              <span className="text-red-600 bg-red-50 text-[10px] font-mono font-bold px-2 py-0.5 rounded-full flex items-center gap-0.5">
                <AlertTriangle className="w-2.5 h-2.5" />
                Risk Factor
              </span>
            </div>
            <div>
              <p className="text-3xl font-display font-extrabold text-slate-900">{kpis.flaggedUsers}</p>
              <p className="text-[10.5px] text-slate-400 mt-0.5">Users flagged for spam detection and verification review</p>
            </div>
          </div>

        </div>

        {/* TWO-COLUMN GRID: Recent activities vs. Moderation sidebar */}
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          
          {/* COLUMN 1 & 2: Recent Activities table */}
          <div className="lg:col-span-2 bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden flex flex-col justify-between">
            <div>
              <div className="p-5 border-b border-slate-200 flex items-center justify-between">
                <h3 className="font-display font-bold text-base text-slate-900">Recent User Activity Feed</h3>
                <span className="text-[10px] font-bold font-mono tracking-wider bg-slate-100 text-slate-600 px-2 py-0.5 rounded uppercase">
                  Real-time cleared
                </span>
              </div>

              <div className="overflow-x-auto">
                <table className="w-full text-left font-sans text-xs">
                  <thead className="bg-slate-50 border-b border-slate-200 font-mono text-slate-500 uppercase tracking-wider text-[10px]">&gt;
                    <tr>
                      <th className="py-4 px-5">User Profiler</th>
                      <th className="py-4 px-5">System Action</th>
                      <th className="py-4 px-5">Target parameters</th>
                      <th className="py-4 px-5">Action status</th>
                      <th className="py-4 px-5">Duration</th>
                      <th className="py-4 px-5 text-right">Moderator</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-105">
                    {activities.map((act) => {
                      const pillStyle: Record<string, string> = {
                        Approved: 'bg-emerald-50 text-emerald-700 border border-emerald-200',
                        Pending: 'bg-orange-50 text-orange-700 border border-orange-200 animate-pulse',
                        Rejected: 'bg-red-50 text-red-700 border border-red-200'
                      };

                      return (
                        <tr key={act.id} className="hover:bg-slate-50/50 transition-colors">
                          <td className="py-3.5 px-5">
                            <div className="flex items-center gap-2">
                              <div className="w-7 h-7 rounded-full overflow-hidden border border-slate-100 flex-shrink-0">
                                <img src={act.userAvatar} alt="User Avatar" className="w-full h-full object-cover" />
                              </div>
                              <span className="font-semibold text-slate-900">{act.userName}</span>
                            </div>
                          </td>
                          <td className="py-3.5 px-5 font-medium text-slate-600">
                            {act.action}
                          </td>
                          <td className="py-3.5 px-5 font-mono text-slate-500">
                            {act.targetItem}
                          </td>
                          <td className="py-3.5 px-5">
                            <span className={`px-2 py-0.5 rounded font-semibold font-mono text-[9px] uppercase tracking-wide ${pillStyle[act.status]}`}>
                              {act.status}
                            </span>
                          </td>
                          <td className="py-3.5 px-5 text-slate-500">
                            {act.time}
                          </td>
                          <td className="py-3.5 px-5 text-right">
                            {act.status === 'Pending' ? (
                              <div className="flex justify-end gap-1">
                                <button
                                  onClick={() => onActionComplete(act.id, 'Approved')}
                                  className="bg-emerald-500 hover:bg-emerald-600 text-white font-bold p-1 rounded cursor-pointer"
                                  title="Approve Action"
                                >
                                  ✔
                                </button>
                                <button
                                  onClick={() => onActionComplete(act.id, 'Rejected')}
                                  className="bg-red-500 hover:bg-red-600 text-white font-bold p-1 rounded cursor-pointer"
                                  title="Reject Flag"
                                >
                                  ✖
                                </button>
                              </div>
                            ) : (
                              <span className="text-[10px] text-slate-400 italic">Resolved</span>
                            )}
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
            </div>

            <div className="bg-slate-50 px-5 py-4 border-t border-slate-200 flex items-center justify-between">
              <span className="text-slate-500">Global system activity sync active</span>
              <div className="flex gap-1">
                <button className="p-1 border border-slate-200 rounded-md bg-white hover:bg-slate-100"><ChevronLeft className="w-3.5 h-3.5" /></button>
                <button className="p-1 border border-slate-200 rounded-md bg-white hover:bg-slate-100"><ChevronRight className="w-3.5 h-3.5" /></button>
              </div>
            </div>

          </div>

          {/* COLUMN 3: Moderation Widget Column */}
          <div className="space-y-6">
            
            {/* Moderation Widget summary */}
            <div className="bg-white rounded-2xl border border-slate-200 p-5 shadow-xs space-y-4">
              <h3 className="font-display font-bold text-base text-slate-900 pb-2 border-b border-slate-100 flex items-center gap-1.5">
                <ShieldCheck className="w-5 h-5 text-orange-500" />
                <span>Content Moderation Queue</span>
              </h3>

              <div className="space-y-3 font-sans text-xs">
                
                <div className="bg-orange-50 text-orange-800 p-3.5 rounded-xl border border-orange-100 flex items-center justify-between">
                  <div>
                    <span className="font-bold text-sm block">12 Listings</span>
                    <p className="text-[10px] text-orange-600 font-medium">Undergoing active physical lab analysis</p>
                  </div>
                  <BarChart2 className="w-5 h-5 text-orange-500 opacity-60" />
                </div>

                <div className="bg-slate-50 text-slate-800 p-3.5 rounded-xl border border-slate-200 flex items-center justify-between">
                  <div>
                    <span className="font-bold text-sm block">5 Photo Flags</span>
                    <p className="text-[10px] text-slate-500 font-medium font-sans">Obscured serial logs or poor lighting</p>
                  </div>
                  <AlertTriangle className="w-5 h-5 text-red-500 opacity-60" />
                </div>

              </div>
            </div>

            {/* Platform session health representation matching Screen 4 visual graphics */}
            <div className="bg-white rounded-2xl border border-slate-200 p-5 shadow-xs space-y-4">
              <div>
                <h3 className="font-display font-bold text-sm text-slate-900 block">Session Traffic Activity</h3>
                <span className="text-[10px] text-slate-400 font-mono mt-0.5">24H active node load balancer</span>
              </div>

              {/* Graphic bars mimicking platform session load */}
              <div className="flex items-end justify-between h-20 px-2 pt-2 border-b border-slate-200">
                {[20, 45, 30, 65, 80, 50, 40, 75, 95, 60, 55, 70, 85, 45].map((val, idx) => (
                  <div
                    key={idx}
                    style={{ height: `${val}%` }}
                    className={`w-1.5 rounded-t-xs transition-colors cursor-pointer hover:bg-orange-500 ${
                      val > 75 ? 'bg-orange-600' : val > 50 ? 'bg-orange-400' : 'bg-slate-300'
                    }`}
                    title={`Session Index ${idx + 1}: ${val}%`}
                  ></div>
                ))}
              </div>

              <div className="flex justify-between text-[10px] text-slate-400 font-semibold font-mono">
                <span>00:00 UTC</span>
                <span>SYSTEM BALANCER LIVE</span>
                <span>24:00 UTC</span>
              </div>
            </div>

            {/* Financial Ledger Pulse box */}
            <div className="bg-slate-900 text-slate-200 rounded-2xl p-5 border border-slate-800 shadow-md">
              <div className="flex items-center justify-between mb-2">
                <span className="text-[10px] font-bold font-mono tracking-wider text-orange-400 uppercase">
                  ESCROW PROTOCOLS
                </span>
                <DollarSign className="w-4 h-4 text-orange-400" />
              </div>
              <h4 className="font-display font-bold text-sm text-white">Clearing Ledger Bank Safety</h4>
              <p className="text-[10.5px] text-slate-400 leading-normal mt-1 flex-shrink-0">
                Weekly dynamic audit validates escrow balances against bank holding parameters. Secure protection active.
              </p>

              {/* simulated ledger state bar */}
              <div className="mt-4 space-y-1.5">
                <div className="w-full h-1.5 bg-slate-800 rounded-full overflow-hidden">
                  <div className="w-[88%] h-full bg-orange-500 rounded-full"></div>
                </div>
                <div className="flex items-center justify-between text-[9px] text-slate-400 font-mono">
                  <span>ESCROW ASSURANCE</span>
                  <span>88% CAP-LIQUIDITY MATCH</span>
                </div>
              </div>

              <button
                type="button"
                onClick={() => alert('Financial ledger sync requested. Permission approved.')}
                className="w-full mt-4 text-center bg-slate-800 hover:bg-slate-700 hover:text-white border border-slate-700 hover:border-slate-600 text-[11px] font-semibold py-2 rounded-xl transition-all cursor-pointer text-slate-300"
              >
                Sync Financial Ledger Audit
              </button>
            </div>

          </div>

        </div>

      </div>
    </div>
  );
}
