import React, { useState } from 'react';
import { Order, ChatMessage } from '../../types';
import { ShieldCheck, Truck, Clock, MapPin, Send, HelpCircle, CheckCircle2, FileText, ChevronRight, MessageSquareCode } from 'lucide-react';
import { motion } from 'motion/react';

interface TransactionTrackerViewProps {
  order: Order;
  onNavigateToFeedback: () => void;
}

export default function TransactionTrackerView({ order, onNavigateToFeedback }: TransactionTrackerViewProps) {
  const [messages, setMessages] = useState<ChatMessage[]>([
    {
      id: 'msg-1',
      sender: 'system',
      senderName: 'System Bot',
      text: `Welcome, John Fletcher. Your order for ${order.bike.name} is successfully stored with payment locked in safe escrow holding. Verification is active.`,
      timestamp: 'Today, 09:12 AM'
    },
    {
      id: 'msg-2',
      sender: 'inspector',
      senderName: 'Liam G. (Laboratory Inspector)',
      text: `Hi John, I'm Liam G. and I've got your Canyon Speedmax mounted on the diagnostic rig. Frame ultrasound diagnostics are showing absolutely perfect structures. Let me know if you want photos of the rear stay or derailleur hanger checks!`,
      timestamp: 'Today, 10:14 AM'
    }
  ]);
  const [chatInput, setChatInput] = useState('');

  const handleSendMessage = (e: React.FormEvent) => {
    e.preventDefault();
    if (!chatInput.trim()) return;

    const userMsg: ChatMessage = {
      id: `msg-${Date.now()}`,
      sender: 'buyer',
      senderName: 'John Fletcher (Buyer)',
      text: chatInput,
      timestamp: 'Just now'
    };

    setMessages((prev) => [...prev, userMsg]);
    setChatInput('');

    // Trigger instant mock reply
    setTimeout(() => {
      const replyMsg: ChatMessage = {
        id: `msg-${Date.now() + 1}`,
        sender: 'inspector',
        senderName: 'Liam G. (Laboratory Inspector)',
        text: `Understood, John! Packaging will be completed securely using high-density foam buffers. Shifting tracking code will trigger shortly!`,
        timestamp: 'Just now'
      };
      setMessages((prev) => [...prev, replyMsg]);
    }, 1500);
  };

  return (
    <div className="bg-slate-50 min-h-screen py-10 font-sans">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        
          {/* Tracker Header */}
          <div className="mb-8 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
            <div>
              <h1 className="text-2xl font-display font-bold text-slate-900">Track Order: #{order.orderId}</h1>
              <p className="text-xs text-slate-500 mt-0.5">Physical laboratory checking timeline, secure escrow payouts and courier tracking parameters</p>
            </div>

            <button
              onClick={onNavigateToFeedback}
              className="px-4.5 py-2.5 bg-orange-600 hover:bg-orange-700 text-white font-bold text-xs rounded-xl shadow-md shadow-orange-600/10 hover:shadow-orange-700/20 cursor-pointer transition-all self-start sm:self-auto"
            >
              <span>Complete Order & Rate Transaction</span>
            </button>
          </div>

          <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 items-start">
            <div className="lg:col-span-7 space-y-6">
              <div className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm">
                <h3 className="font-display font-bold text-base text-slate-900 mb-6 pb-2.5 border-b border-slate-100">
                  Transaction Status Timeline
                </h3>
                <div className="space-y-8 relative before:absolute before:left-3 before:top-2 before:bottom-2 before:w-0.5 before:bg-slate-250">
                  <div className="flex items-start gap-4 relative z-10">
                    <div className="w-6.5 h-6.5 rounded-full bg-emerald-500 text-white flex items-center justify-center font-bold text-xs shadow-sm">
                      ✓
                    </div>
                    <div className="space-y-0.5">
                      <h4 className="text-xs font-bold text-slate-900">Order Placed & Escrow Locked</h4>
                      <p className="text-[10px] text-emerald-600 font-semibold font-mono uppercase">Completed • June 06, 2026</p>
                      <p className="text-[11px] text-slate-500">Funds totaling $8,985 USD safely secured inside holding parameters.</p>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
      </div>
    </div>
  );
}
