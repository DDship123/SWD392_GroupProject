import React, { createContext, useContext, useEffect, useState } from 'react';
import { getMe } from '../api/auth';
import { useSession } from '../store/session';
import { UserDto } from '../api/types';

interface AuthContextValue {
  user: UserDto | null;
  loading: boolean;
  error?: string | null;
  setToken: (token: string | null) => void;
  refresh: () => Promise<void>;
  logout: () => void;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<UserDto | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const setToken = (token: string | null) => {
    if (token) {
      window.localStorage.setItem('token', token);
      // set token in shared session store so api client picks it up
      try { useSession.getState().setSession(token, null); } catch {}
      // attempt to refresh immediately when new token is set
      void refresh();
    } else {
      window.localStorage.removeItem('token');
      window.localStorage.removeItem('demoUser');
      try { useSession.getState().clear(); } catch {}
      setUser(null);
    }
  };

  const logout = () => {
    window.localStorage.removeItem('token');
    window.localStorage.removeItem('demoUser');
    setUser(null);
  };

  const refresh = async () => {
    const token = window.localStorage.getItem('token');
    if (!token) {
      // no token; ensure no demo user persisted
      const demo = window.localStorage.getItem('demoUser');
      if (demo) {
        try {
          const parsed = JSON.parse(demo) as UserDto;
          setUser(parsed);
          setError(null);
        } catch {
          setUser(null);
        }
      } else {
        setUser(null);
      }
      return;
    }
    setLoading(true);
    try {
      // If using the demo token or a demoUser exists, load demo user locally
      const demo = window.localStorage.getItem('demoUser');
      if (token === 'demo-token' && demo) {
        const parsed = JSON.parse(demo) as UserDto;
        setUser(parsed);
        setError(null);
        setLoading(false);
        try { useSession.getState().setSession(token, parsed as any); } catch {}
        return;
      }
      const me = await getMe();
      setUser(me);
      setError(null);
      try { useSession.getState().setSession(token!, me as any); } catch {}
    } catch (err: any) {
      // If API fails but a demo user exists, use that for offline/demo mode
      const demo = window.localStorage.getItem('demoUser');
      if (demo) {
        try {
          const parsed = JSON.parse(demo) as UserDto;
          setUser(parsed);
          try { useSession.getState().setSession(token ?? 'demo-token', parsed as any); } catch {}
          setError(null);
        } catch (e) {
          setUser(null);
          setError(err?.message || JSON.stringify(err));
        }
      } else {
        setUser(null);
        setError(err?.message || JSON.stringify(err));
      }
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    // attempt auto-restore on provider mount
    void refresh();
  }, []);

  return (
    <AuthContext.Provider value={{ user, loading, error, setToken, refresh, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}
