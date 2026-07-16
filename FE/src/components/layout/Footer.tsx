import React from 'react';
import { Bike, ArrowUpRight, ShieldCheck, HelpCircle, Truck, Heart } from 'lucide-react';

export default function Footer() {
  return (
    <footer className="bg-slate-900 text-slate-400 font-sans border-t border-slate-800">
      
      {/* Dynamic guarantees strip */}
      <div className="bg-orange-600 text-white py-4">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 grid grid-cols-1 sm:grid-cols-3 gap-6 text-center text-sm font-medium">
          <div className="flex items-center justify-center gap-2">
            <ShieldCheck className="w-5 h-5 opacity-90" />
            <span>85-Point Laboratory Inspection Guaranteed</span>
          </div>
          <div className="flex items-center justify-center gap-2 border-slate-500/20 sm:border-x px-4">
            <Truck className="w-5 h-5 opacity-90" />
            <span>Fully Insured Secure Bike Delivery</span>
          </div>
          <div className="flex items-center justify-center gap-2">
            <HelpCircle className="w-5 h-5 opacity-90" />
            <span>14-Day Free Returns, No Questions Asked</span>
          </div>
        </div>
      </div>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12 md:py-16">
        <div className="grid grid-cols-2 md:grid-cols-5 gap-8">
          
          <div className="col-span-2 space-y-4">
            <div className="flex items-center gap-2 text-white">
              <div className="w-9 h-9 rounded-xl bg-orange-600 flex items-center justify-center">
                <Bike className="w-5 h-5 text-white stroke-[2.5]" />
              </div>
              <span className="font-display font-bold text-xl tracking-tight">
                Velo<span className="text-orange-500">Trade</span>
              </span>
            </div>
            <p className="text-sm text-slate-400 max-w-sm leading-relaxed">
              We provide the gold standard for high-performance cycling commerce. Buying or selling professional racing rigs has never been so premium, fully certified, or transparent.
            </p>
            <div className="flex gap-4">
              <span className="text-xs bg-slate-800 text-slate-300 font-mono px-2 py-1 rounded">London Labs</span>
              <span className="text-xs bg-slate-800 text-slate-300 font-mono px-2 py-1 rounded">Milan Lab</span>
              <span className="text-xs bg-slate-800 text-slate-300 font-mono px-2 py-1 rounded">Denver Lab</span>
            </div>
          </div>

          <div>
            <h3 className="font-display font-semibold text-white text-sm tracking-wide uppercase mb-4">Explore</h3>
            <ul className="space-y-2.5 text-sm">
              <li><span className="hover:text-white transition-colors cursor-pointer">Road Bikes</span></li>
              <li><span className="hover:text-white transition-colors cursor-pointer">Gravel / CX</span></li>
              <li><span className="hover:text-white transition-colors cursor-pointer">MTB (Dual Shock)</span></li>
              <li><span className="hover:text-white transition-colors cursor-pointer">TT / Tri Machines</span></li>
            </ul>
          </div>

          <div>
            <h3 className="font-display font-semibold text-white text-sm tracking-wide uppercase mb-4">Inspections</h3>
            <ul className="space-y-2.5 text-sm">
              <li><span className="hover:text-white transition-colors cursor-pointer flex items-center gap-1">Physical Lab Check <ArrowUpRight className="w-3 h-3 text-slate-500" /></span></li>
              <li><span className="hover:text-white transition-colors cursor-pointer">85-Point Schema</span></li>
              <li><span className="hover:text-white transition-colors cursor-pointer">Frame Ultrasound</span></li>
              <li><span className="hover:text-white transition-colors cursor-pointer">Warranty Transfers</span></li>
            </ul>
          </div>

        </div>

        <div className="border-t border-slate-800 mt-12 pt-8 flex flex-col md:flex-row items-center justify-between gap-4 text-xs">
          <p>© 2026 VeloTrade Technologies Inc. Built with Swiss precision and high-performance engineering.</p>
          <p className="flex items-center gap-1 text-slate-500">
            Engineered with <Heart className="w-3 h-3 text-orange-500 fill-orange-500" /> for elite cyclists everywhere.
          </p>
        </div>
      </div>
    </footer>
  );
}
