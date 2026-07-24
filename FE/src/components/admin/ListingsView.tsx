import React from 'react';
import { Bike } from '../../types';

interface Props {
  bikes: Bike[];
}

export default function ListingsView({ bikes }: Props) {
  return (
    <section className="max-w-6xl mx-auto py-12 px-4">
      <h2 className="text-2xl font-semibold mb-4">Listings</h2>
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        {bikes.map((b) => (
          <div key={b.id} className="bg-white rounded shadow p-3">
            <img src={b.image} alt={b.name} className="w-full h-36 object-cover rounded" />
            <div className="mt-2">
              <div className="font-medium">{b.name}</div>
              <div className="text-xs text-slate-500">{b.brand} · £{b.price}</div>
            </div>
          </div>
        ))}
      </div>
    </section>
  );
}
