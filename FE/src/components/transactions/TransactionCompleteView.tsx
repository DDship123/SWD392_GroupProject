import React, { useState } from 'react';
import { ShieldCheck, Star, Camera, Upload, CheckCircle, Award, Compass, Gift } from 'lucide-react';
import { motion } from 'motion/react';

interface TransactionCompleteViewProps {
  onReturnToHome: () => void;
}

export default function TransactionCompleteView({ onReturnToHome }: TransactionCompleteViewProps) {
  const [conditionStars, setConditionStars] = useState(5);
  const [commStars, setCommStars] = useState(5);
  const [comment, setComment] = useState('Absolutely pristine rig. Exactly as certified in the laboratory reports. Shifting is sharp and the carbon structures are immaculate under speed!');
  const [imageFiles, setImageFiles] = useState<string[]>([
    'https://images.unsplash.com/photo-1544192240-4a34fed0104c?auto=format&fit=crop&q=80&w=400'
  ]);
  const [submitted, setSubmitted] = useState(false);

  const triggerUploadMock = () => {
    setImageFiles((prev) => [
      ...prev,
      'https://images.unsplash.com/photo-1532298229144-0ec0c57515c7?auto=format&fit=crop&q=80&w=400'
    ]);
  };

  const handleReviewSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setSubmitted(true);
  };

  return (
    <div className="bg-slate-50 min-h-screen py-12 px-4 sm:px-6 lg:px-8 font-sans">
      <div className="max-w-2xl mx-auto space-y-6">
        
          {/* TOP DYNAMIC SUCCESS BANNER */}
          <div className="bg-white rounded-2xl border border-slate-200 p-8 text-center sm:p-10 shadow-sm space-y-4">
            <div className="w-16 h-16 rounded-full bg-emerald-100 text-emerald-600 flex items-center justify-center mx-auto shadow-sm">
              <CheckCircle className="w-10 h-10 fill-emerald-100" />
            </div>

            <div className="space-y-1">
              <span className="text-[10px] font-bold font-mono tracking-wider text-orange-500 uppercase block">
                TRANSACTION SECURELY CONCLUDED
              </span>
              <h1 className="text-3xl font-display font-extrabold text-slate-900 tracking-tight">Escrow Funds Released!</h1>
              <p className="text-xs text-slate-500 max-w-sm mx-auto leading-normal">
                Thanks for purchasing through VeloTrade. The seller has been remunerated and security escrow protocols completed successfully.
              </p>
            </div>
          </div>

      </div>
    </div>
  );
}
