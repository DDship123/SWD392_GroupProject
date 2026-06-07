import React, { useState } from 'react';
import { Bike } from '../../types';
import { ShieldCheck, Truck, ArrowLeft, ArrowUpRight, HelpCircle, Star, MessageSquare, Compass, BadgeCheck, CheckCircle2 } from 'lucide-react';
import { motion } from 'motion/react';

interface ProductDetailViewProps {
  bike: Bike;
  onGoBack: () => void;
  onBuyNow: (bike: Bike) => void;
}

export default function ProductDetailView({ bike, onGoBack, onBuyNow }: ProductDetailViewProps) {
  const [selectedImage, setSelectedImage] = useState(bike.image);

  // Collect thumb list
  const thumbnails = [bike.image, ...(bike.additionalImages || [])];

  return (
    <div className="bg-slate-50 min-h-screen py-10 font-sans">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        
          {/* Breadcrumb row & Back Navigation button matches Screen 7 layout */}
          <div className="mb-6 flex flex-wrap items-center justify-between text-xs text-slate-500 gap-4">
            <button
              onClick={onGoBack}
              className="flex items-center gap-1.5 font-semibold text-slate-600 hover:text-slate-900 group transition-colors"
            >
              <ArrowLeft className="w-4 h-4 group-hover:-translate-x-0.5 transition-transform" />
              <span>Back to Inventory Marketplace</span>
            </button>

            <div className="flex items-center gap-1.5 font-medium">
              <span>Marketplace</span>
              <span>/</span>
              <span className="capitalize">{bike.brand} Cycles</span>
              <span>/</span>
              <span className="text-slate-900 font-bold">{bike.name}</span>
            </div>
          </div>

      </div>
    </div>
  );
}
