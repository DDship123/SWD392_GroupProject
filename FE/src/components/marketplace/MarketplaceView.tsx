import React, { useState, useMemo } from 'react';
import { Bike } from '../../types';
import { Search, MapPin, Sliders, CheckCircle2, ChevronRight, Award, Compass, Heart, ArrowRight } from 'lucide-react';
import { motion } from 'motion/react';

interface MarketplaceViewProps {
  bikes: Bike[];
  onSelectBike: (bike: Bike) => void;
  onNavigateToSell: () => void;
}

export default function MarketplaceView({ bikes, onSelectBike, onNavigateToSell }: MarketplaceViewProps) {
  const [searchTerm, setSearchTerm] = useState('');
  const [selectedDiscipline, setSelectedDiscipline] = useState<string>('All');
  const [selectedCondition, setSelectedCondition] = useState<string>('All');

  // Multi-discipline taxonomy mapping
  const discDetails: Record<string, string[]> = {
    Road: ['Aerodynamics', 'Climbing', 'Endurance'],
    Mountain: ['Full Suspension', 'Enduro', 'Cross Country'],
    Hybrid: ['Commuting', 'Urban Versatility', 'Gravel Roads'],
  };

  const filteredBikes = useMemo(() => {
    return bikes.filter((bike) => {
      const matchesSearch =
        bike.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
        bike.brand.toLowerCase().includes(searchTerm.toLowerCase()) ||
        bike.groupset.toLowerCase().includes(searchTerm.toLowerCase());

      const isMtb = bike.name.toLowerCase().includes('spectral') || bike.name.toLowerCase().includes('epic') || bike.name.toLowerCase().includes('firebird');
      const isRoad = !isMtb && !bike.name.toLowerCase().includes('hybrid');
      const isHybrid = bike.name.toLowerCase().includes('hybrid') || bike.name.toLowerCase().includes('commute');

      let matchesDiscipline = true;
      if (selectedDiscipline === 'Road') matchesDiscipline = isRoad;
      if (selectedDiscipline === 'Mountain') matchesDiscipline = isMtb;
      if (selectedDiscipline === 'Hybrid') matchesDiscipline = isHybrid;

      let matchesCondition = true;

      return matchesSearch && matchesDiscipline && matchesCondition;
    });
  }, [bikes, searchTerm, selectedDiscipline, selectedCondition]);

  return (
    <div className="bg-slate-50 min-h-screen py-10 font-sans">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="mb-6 flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-display font-bold text-slate-900">Marketplace</h1>
            <p className="text-xs text-slate-500 mt-0.5">Premium curated pre-owned bikes with verified inspection records</p>
          </div>
          <div className="flex items-center gap-3">
            <button onClick={onNavigateToSell} className="px-4 py-2 bg-orange-500 text-white rounded-xl">Sell a Bike</button>
          </div>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
          {filteredBikes.map((b) => (
            <div key={b.id} className="bg-white rounded-2xl border border-slate-200 p-4 shadow-sm cursor-pointer" onClick={() => onSelectBike(b)}>
              <div className="w-full aspect-video rounded-xl overflow-hidden bg-slate-100 mb-3">
                <img src={b.image} alt="" className="w-full h-full object-cover" />
              </div>
              <h4 className="font-display font-bold text-slate-900 text-sm">{b.name}</h4>
              <div className="flex items-center justify-between mt-2 text-xs text-slate-500">
                <span>{b.brand}</span>
                <span className="font-bold text-slate-900">${b.price.toLocaleString()}</span>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
