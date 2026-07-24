import React from 'react';
import { ActiveView, SystemActivity } from '../../types';

interface Props {
  userRole: 'buyer' | 'seller' | 'inspector' | 'admin';
}

export default function ProfileView({ userRole }: Props) {
  return (
    <section className="max-w-6xl mx-auto py-12 px-4">
      <div className="bg-white shadow rounded-lg p-6">
        <h2 className="text-2xl font-semibold mb-2">Account Profile</h2>
        <p className="text-sm text-slate-500 mb-4">Role: <span className="font-medium text-slate-800">{userRole}</span></p>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <div className="col-span-1 bg-slate-50 p-4 rounded-md">
            <div className="h-28 w-28 rounded-full bg-gradient-to-br from-orange-400 to-orange-600 mx-auto" />
            <p className="text-center mt-3 font-medium">User Name</p>
            <p className="text-center text-xs text-slate-400">member since 2024</p>
          </div>

          <div className="md:col-span-2 bg-white p-4 rounded-md border">
            <h3 className="font-medium mb-2">Account Details</h3>
            <div className="grid grid-cols-2 gap-3 text-sm text-slate-600">
              <div><strong>Email:</strong> you@domain.com</div>
              <div><strong>Phone:</strong> +44 20 7946 0000</div>
              <div><strong>Location:</strong> London, UK</div>
              <div><strong>Preferences:</strong> Notifications on</div>
            </div>
          </div>
        </div>
      </div>
    </section>
  );
}
