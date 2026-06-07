import React, { useState } from 'react';
import { Bike, ListingDraft } from '../../types';
import { FileText, Camera, Shield, CheckCircle, Upload, ArrowRight, Save, Info, Sparkles, ChevronLeft } from 'lucide-react';
import { motion } from 'motion/react';

interface CreateListingViewProps {
  onAddBike: (newBike: Bike) => void;
  onNavigateToDrafts: () => void;
}

export default function CreateListingView({ onAddBike, onNavigateToDrafts }: CreateListingViewProps) {
  // Main form inputs matches Screen 2 elements
  const [name, setName] = useState('Pinarello Dogma F12 Carbon Core');
  const [brand, setBrand] = useState('Pinarello');
  const [modelYear, setModelYear] = useState('2023');
  const [price, setPrice] = useState('9800');
  const [condition, setCondition] = useState<'Pristine' | 'Like New' | 'Excellent' | 'Great'>('Pristine');
  const [frameSize, setFrameSize] = useState('54 cm');
  const [groupset, setGroupset] = useState('Shimano Dura-Ace Di2');
  const [weight, setWeight] = useState('7.2 kg');
  const [material, setMaterial] = useState('Torayca T1100 Carbon');
  const [wheelset, setWheelset] = useState('Fulcrum Wind 400 DB');
  const [description, setDescription] = useState('High fidelity elite road machine compiled by personal request. Immaculate frame maintenance. No blemishes.');

  const [images, setImages] = useState<string[]>([
    'https://images.unsplash.com/photo-1544192240-4a34fed0104c?auto=format&fit=crop&q=80&w=400'
  ]);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [isSavedAlert, setIsSavedAlert] = useState(false);

  // Simulated drag trigger photo list
  const addSampleImage = () => {
    const urls = [
      'https://images.unsplash.com/photo-1532298229144-0ec0c57515c7?auto=format&fit=crop&q=80&w=400',
      'https://images.unsplash.com/photo-1571068316344-75bc76f77891?auto=format&fit=crop&q=80&w=400',
      'https://images.unsplash.com/photo-1502744688674-c619d1586c9e?auto=format&fit=crop&q=80&w=400'
    ];
    const newUrl = urls[images.length % urls.length];
    setImages([...images, newUrl]);
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setIsSubmitting(true);
    const newBike: Bike = {
      id: `bike-${Date.now()}`,
      name,
      brand,
      price: parseInt(price, 10),
      image: images[0],
      additionalImages: images.slice(1),
      isVerified: false,
      sellerName: 'Marco Bianchi',
      groupset,
    } as Bike;

    setTimeout(() => {
      onAddBike(newBike);
      setIsSubmitting(false);
      setIsSavedAlert(true);
      setTimeout(() => setIsSavedAlert(false), 2200);
    }, 900);
  };

  return (
    <div className="bg-slate-50 min-h-screen py-10 font-sans">
      <div className="max-w-3xl mx-auto px-4 sm:px-6 lg:px-8">
        <form onSubmit={handleSubmit} className="space-y-6 bg-white rounded-2xl border border-slate-200 p-6 shadow-sm">
          <div className="flex items-center justify-between">
            <div>
              <h1 className="text-xl font-display font-bold text-slate-900">Create New Listing</h1>
              <p className="text-xs text-slate-500 mt-0.5">Fill the bike details and submit for laboratory inspection queue.</p>
            </div>
            <button type="button" onClick={onNavigateToDrafts} className="text-xs font-bold text-slate-600">View Drafts</button>
          </div>

          {/* Form fields (simplified for brevity) */}
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <input value={name} onChange={(e) => setName(e.target.value)} className="p-3 border border-slate-200 rounded-xl" />
            <input value={brand} onChange={(e) => setBrand(e.target.value)} className="p-3 border border-slate-200 rounded-xl" />
            <input value={modelYear} onChange={(e) => setModelYear(e.target.value)} className="p-3 border border-slate-200 rounded-xl" />
            <input value={price} onChange={(e) => setPrice(e.target.value)} className="p-3 border border-slate-200 rounded-xl" />
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
            <button type="button" onClick={addSampleImage} className="py-2 px-3 bg-slate-100 rounded-xl">Add Image</button>
            <div className="col-span-2 flex gap-2">
              {images.map((img, i) => (
                <div key={i} className="w-20 h-14 rounded overflow-hidden bg-slate-100">
                  <img src={img} alt="" className="w-full h-full object-cover" />
                </div>
              ))}
            </div>
          </div>

          <div className="flex justify-end gap-3">
            <button type="button" onClick={() => setIsSavedAlert(true)} className="px-4 py-2 bg-white border border-slate-200 rounded-xl">Save Draft</button>
            <button type="submit" className="px-4 py-2 bg-orange-500 text-white rounded-xl">{isSubmitting ? 'Publishing...' : 'Publish & Submit'}</button>
          </div>
        </form>
      </div>
    </div>
  );
}
