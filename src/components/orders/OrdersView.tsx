import React from 'react';
import { Order } from '../../types';

interface Props {
  orders: Order[];
}

export default function OrdersView({ orders }: Props) {
  return (
    <section className="max-w-6xl mx-auto py-12 px-4">
      <h2 className="text-2xl font-semibold mb-4">My Orders</h2>
      <div className="space-y-4">
        {orders.length === 0 && (
          <div className="bg-white p-6 rounded shadow text-slate-500">No orders yet.</div>
        )}
        {orders.map((o) => (
          <div key={o.orderId} className="bg-white rounded shadow p-4 flex items-center justify-between">
            <div>
              <div className="font-medium">{o.orderId} · {o.bike.name}</div>
              <div className="text-xs text-slate-500">{o.date} · {o.status}</div>
            </div>
            <div className="text-right text-sm text-slate-600">Total: £{o.paymentSummary.total}</div>
          </div>
        ))}
      </div>
    </section>
  );
}
