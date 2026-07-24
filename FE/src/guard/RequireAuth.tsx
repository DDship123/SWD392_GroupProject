import React from 'react';
import { useAuth } from '../context/AuthContext';

interface RequireAuthProps {
  children: React.ReactNode;
  onUnauthorized?: () => void;
  allowRoles?: string[];
}

export default function RequireAuth({ children, onUnauthorized, allowRoles }: RequireAuthProps) {
  const auth = useAuth();

  if (auth.loading) return <div>Loading...</div>;

  if (!auth.user) {
    if (onUnauthorized) onUnauthorized();
    return null;
  }

  if (allowRoles && allowRoles.length > 0) {
    const roles = auth.user.roles || [];
    const matched = roles.some((r) => allowRoles.includes(r));
    if (!matched) {
      if (onUnauthorized) onUnauthorized();
      return null;
    }
  }

  return <>{children}</>;
}
