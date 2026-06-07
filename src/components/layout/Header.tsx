import React, { useState } from 'react';
import { ActiveView } from '../../types';
import { Bike, Search, Bell, MessageSquare, User, Menu, X, Sliders, ChevronDown } from 'lucide-react';
import { motion, AnimatePresence } from 'motion/react';

interface HeaderProps {
  currentView: ActiveView;
  setView: (view: ActiveView) => void;
  userRole: 'buyer' | 'seller' | 'inspector' | 'admin';
  setUserRole: (role: 'buyer' | 'seller' | 'inspector' | 'admin') => void;
  onLogout: () => void;
}

export default function Header({ currentView, setView, userRole, setUserRole, onLogout }: HeaderProps) {
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [demoPanelOpen, setDemoPanelOpen] = useState(true);

  const navigationItems: { name: string; view: ActiveView }[] = (() => {
    // Role-based navigation
    switch (userRole) {
      case 'seller':
        return [
          { name: 'Marketplace', view: 'marketplace' },
          { name: 'Sell Bike', view: 'create-listing' },
          { name: 'My Listings', view: 'my-listings' },
          { name: 'Profile', view: 'profile' },
        ];
      case 'inspector':
        return [
          { name: 'Marketplace', view: 'marketplace' },
          { name: 'Inspection Queue', view: 'inspection-workflow' },
          { name: 'Inspection History', view: 'inspection-history' },
          { name: 'Profile', view: 'profile' },
        ];
      case 'admin':
        return [
          { name: 'Marketplace', view: 'marketplace' },
          { name: 'Admin Dashboard', view: 'system-overview' },
          { name: 'Users', view: 'users' },
          { name: 'Listings', view: 'listings' },
          { name: 'Reports', view: 'reports' },
          { name: 'Profile', view: 'profile' },
        ];
      case 'buyer':
      default:
        return [
          { name: 'Marketplace', view: 'marketplace' },
          { name: 'My Orders', view: 'orders' },
          { name: 'Profile', view: 'profile' },
        ];
    }
  })();

  return (
    <header className="relative z-40 bg-white border-b border-slate-200">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex items-center justify-between h-20">
          
          {/* Logo Section */}
          <div className="flex items-center gap-3 cursor-pointer" onClick={() => setView('marketplace')}>
            <div className="flex items-center justify-center w-10 h-10 rounded-xl bg-orange-500 text-white shadow-md shadow-orange-500/20">
              <Bike className="w-6 h-6 stroke-[2.5]" />
            </div>
            <div>
              <span className="font-display font-bold text-2xl tracking-tight text-slate-900">
                Velo<span className="text-orange-500">Trade</span>
              </span>
              <p className="text-[9px] text-slate-400 font-mono tracking-wider uppercase -mt-1 font-bold">Elite Cycling Exchange</p>
            </div>
          </div>

          {/* Desktop Nav Items */}
          <nav className="hidden md:flex space-x-1">
            {navigationItems.map((item) => {
              const isActive = currentView === item.view;
              return (
                <button
                  key={item.view}
                  onClick={() => setView(item.view)}
                  className={`relative px-4 py-2 rounded-lg font-sans text-sm font-medium transition-all ${
                    isActive
                      ? 'text-orange-600 bg-orange-50'
                      : 'text-slate-600 hover:text-slate-950 hover:bg-slate-50'
                  }`}
                >
                  {item.name}
                </button>
              );
            })}
          </nav>

          {/* Right Action Icons */}
          <div className="hidden md:flex items-center gap-4">
            {/* Search Trigger */}
            <div className="relative">
              <input
                type="text"
                placeholder="Search bikes..."
                className="w-48 xl:w-60 pl-9 pr-4 py-1.5 rounded-full border border-slate-200 text-xs font-sans focus:outline-none focus:ring-2 focus:ring-orange-500/20 focus:border-orange-500 transition-all placeholder:text-slate-400 bg-slate-50/50"
              />
              <Search className="absolute left-3 top-2.5 w-3.5 h-3.5 text-slate-400" />
            </div>

            {/* Logout Button */}
            <div>
              <button
                onClick={() => {
                  if (typeof onLogout === 'function') onLogout();
                }}
                className="px-3 py-1 text-xs bg-white border border-slate-200 rounded-md hover:bg-slate-50"
              >
                Logout
              </button>
            </div>
          </div>
        </div>
      </div>
    </header>
  );
}
