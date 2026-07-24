import React, { useState } from 'react';
import { ActiveView } from '../../types';
import { Bike, ArrowRight, ShieldCheck, HelpCircle, Lock, Mail, Compass, Star } from 'lucide-react';
import { motion } from 'motion/react';
import { login, register } from '../../api/auth';
import { useAuth } from '../../context/AuthContext';

interface AuthViewProps {
  initialTab?: 'login' | 'register';
  onLoginSuccess: (role: 'buyer' | 'seller' | 'inspector' | 'admin') => void;
}

export default function AuthView({ initialTab = 'login', onLoginSuccess }: AuthViewProps) {
  const [tab, setTab] = useState<'login' | 'register'>(initialTab);
  const [email, setEmail] = useState('marco.bianchi@velotrade.sport');
  const [password, setPassword] = useState('dura_ace_carbon123');
  const [userRole, setUserRole] = useState<'buyer' | 'seller' | 'inspector' | 'admin'>('seller');
  const [fullName, setFullName] = useState('Marco Bianchi');
  const [goal, setGoal] = useState<'buyer' | 'seller' | 'both'>('both');

  const [isLoading, setIsLoading] = useState(false);
  const auth = useAuth();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setIsLoading(true);
    try {
      if (tab === 'login') {
        const resp = await login(email, password);
        const token = resp?.accessToken || resp?.token || resp?.data?.token;
        if (token) {
          auth.setToken(token);
          await auth.refresh();
        }
        if (onLoginSuccess) onLoginSuccess(userRole);
      } else {
        // register
        const payload = { email, password, fullName, role: userRole };
        const resp = await register(payload);
        const token = resp?.accessToken || resp?.token || resp?.data?.token;
        if (token) {
          auth.setToken(token);
          await auth.refresh();
        }
        if (onLoginSuccess) onLoginSuccess(userRole);
      }
    } catch (err: any) {
      console.error('Auth failed, falling back to demo user', err);
      // Fallback: create a demo token + demo user so dev can continue without API
      const demoUser = {
        id: 'demo-' + Date.now(),
        email,
        fullName,
        roles: [userRole.toUpperCase()],
      } as any;
      window.localStorage.setItem('demoUser', JSON.stringify(demoUser));
      const demoToken = 'demo-token';
      auth.setToken(demoToken);
      // make refresh load demo user
      await auth.refresh();
      if (onLoginSuccess) onLoginSuccess(userRole);
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="bg-slate-50 min-h-screen grid grid-cols-1 lg:grid-cols-12 overflow-hidden font-sans">
      
      {/* LEFT SPLIT COLUMN: Branding & Image (Matches Screen 5) */}
      <div className="lg:col-span-5 relative hidden lg:flex flex-col justify-between p-12 bg-slate-950 text-white min-h-[500px]">
        
        {/* Backdrop premium pic overlay */}
        <div className="absolute inset-0 z-0 opacity-45">
          <img
            src="https://images.unsplash.com/photo-1485965120184-e220f721d03e?auto=format&fit=crop&q=80&w=1200"
            alt="Pro Cyclist climbing mountain"
            className="w-full h-full object-cover scale-102"
          />
          <div className="absolute inset-0 bg-gradient-to-t from-slate-950 via-slate-900/80 to-transparent"></div>
        </div>

        {/* Brand Header */}
        <div className="relative z-10 flex items-center gap-2">
          <div className="w-10 h-10 rounded-xl bg-orange-500 flex items-center justify-center text-white font-bold">
            <Bike className="w-6 h-6 stroke-[2.5]" />
          </div>
          <div>
            <span className="font-display font-bold text-2xl">
              Velo<span className="text-orange-500">Trade</span>
            </span>
          </div>
        </div>

      </div>

      {/* RIGHT SPLIT COLUMN: Authenticator Card Form */}
      <div className="lg:col-span-7 flex items-center justify-center p-6 sm:p-12 md:p-16 min-h-screen">
        <div className="w-full max-w-md bg-white rounded-2xl border border-slate-200 p-8 shadow-sm space-y-6">
          
          {/* Form Header selector */}
          <div className="flex flex-col space-y-2">
            <div className="flex border-b border-slate-200 gap-4 mb-4">
              <button
                onClick={() => setTab('login')}
                className={`pb-2.5 text-sm font-bold border-b-2 transition-colors cursor-pointer ${
                  tab === 'login' ? 'border-orange-500 text-slate-900' : 'border-transparent text-slate-400 hover:text-slate-600'
                }`}
              >
                Sign In to Account
              </button>
              <button
                onClick={() => setTab('register')}
                className={`pb-2.5 text-sm font-bold border-b-2 transition-colors cursor-pointer ${
                  tab === 'register' ? 'border-orange-500 text-slate-900' : 'border-transparent text-slate-400 hover:text-slate-600'
                }`}
              >
                Create New Account
              </button>
            </div>

            <h2 className="text-2xl font-display font-bold text-slate-900">
              {tab === 'login' ? 'Welcome Back!' : 'Begin the Elite Experience'}
            </h2>
            <p className="text-xs text-slate-500">
              {tab === 'login'
                ? 'Sign in to review inspections, finalize escrow payments, or track carbon shipping shipments'
                : 'Select your cycling goals and configure a high-protection password to get started in seconds.'}
            </p>
          </div>

          <form onSubmit={handleSubmit} className="space-y-4">
            
            {/* If Register: Full Name & Primary Goal selection indicators */}
            {tab === 'register' && (
              <>
                <div>
                  <label className="text-[11px] font-bold text-slate-600 uppercase tracking-wider block mb-1">
                    Your Full Name
                  </label>
                  <input
                    type="text"
                    required
                    value={fullName}
                    onChange={(e) => setFullName(e.target.value)}
                    className="w-full px-3.5 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-orange-500/20 focus:border-orange-500"
                    placeholder="e.g. Jean-Pierre"
                  />
                </div>
              </>
            )}

            {/* Email Address Selection */}
            <div>
              <label className="text-[11px] font-bold text-slate-600 uppercase tracking-wider block mb-1">
                Email Address
              </label>
              <div className="relative">
                <input
                  type="email"
                  required
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  className="w-full pl-10 pr-4 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-orange-500/20 focus:border-orange-500 bg-white"
                  placeholder="marco@velotrade.sport"
                />
                <Mail className="absolute left-3.5 top-3 w-4 h-4 text-slate-400" />
              </div>
            </div>

            {/* Password input */}
            <div>
              <div className="flex items-center justify-between mb-1">
                <label className="text-[11px] font-bold text-slate-600 uppercase tracking-wider block">
                  Password Key
                </label>
                {tab === 'login' && (
                  <span className="text-[10px] text-orange-600 hover:underline cursor-pointer">
                    Forgot Key?
                  </span>
                )}
              </div>
              <div className="relative">
                <input
                  type="password"
                  required
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  className="w-full pl-10 pr-4 py-2.5 border border-slate-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-orange-500/20 focus:border-orange-500 bg-white"
                  placeholder="••••••••••••••"
                />
                <Lock className="absolute left-3.5 top-3 w-4 h-4 text-slate-400" />
              </div>
            </div>

            {/* Simulated Workspace Role switch (Buyer, Seller, Inspector, Admin) */}
            <div className="bg-slate-100 p-2.5 rounded-xl border border-slate-200/50 space-y-2">
              <span className="text-[9.5px] font-extrabold uppercase font-mono tracking-wide text-slate-500 block">
                [Demo Setting] Choose Simulated Login Session Role:
              </span>
              <div className="grid grid-cols-4 gap-1.5">
                {[
                  { id: 'buyer', label: 'Buyer' },
                  { id: 'seller', label: 'Seller' },
                  { id: 'inspector', label: 'Inspector' },
                  { id: 'admin', label: 'Admin' }
                ].map((role) => (
                  <button
                    key={role.id}
                    type="button"
                    onClick={() => setUserRole(role.id as any)}
                    className={`py-1.5 rounded-md text-[10px] font-mono font-bold uppercase transition-all cursor-pointer text-center ${
                      userRole === role.id
                        ? 'bg-slate-900 text-white shadow-xs'
                        : 'bg-white text-slate-600 hover:bg-slate-50 border border-slate-200'
                    }`}
                  >
                    {role.label}
                  </button>
                ))}
              </div>
            </div>

            {/* Action Submit */}
            <button
              type="submit"
              className="w-full bg-orange-500 hover:bg-orange-600 text-white font-bold text-sm py-3 rounded-xl transition-all shadow-md shadow-orange-500/10 hover:shadow-orange-500/20 flex items-center justify-center gap-1.5 cursor-pointer mt-2"
            >
              <span>{tab === 'login' ? 'Secure Login Now' : 'Create Velo Account'}</span>
              <ArrowRight className="w-4 h-4" />
            </button>

          </form>

        </div>
      </div>

    </div>
  );
}
