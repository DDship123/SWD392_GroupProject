import React from 'react';
import { SystemActivity } from '../../types';

interface Props {
  activities: SystemActivity[];
}

export default function UsersView({ activities }: Props) {
  return (
    <section className="max-w-6xl mx-auto py-12 px-4">
      <h2 className="text-2xl font-semibold mb-4">Users</h2>
      <div className="bg-white rounded shadow p-4">
        <p className="text-sm text-slate-500">Recent active users and system logs (placeholder)</p>
        <div className="divide-y mt-4">
          {activities.map((a) => (
            <div key={a.id} className="py-3 flex items-center gap-3">
              <img src={a.userAvatar} className="w-10 h-10 rounded-full" />
              <div>
                <div className="font-medium">{a.userName}</div>
                <div className="text-xs text-slate-500">{a.action} {a.targetItem}</div>
              </div>
            </div>
          ))}
        </div>
      </div>
    </section>
  );
}
