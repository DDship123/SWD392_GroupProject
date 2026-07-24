import { useEffect } from 'react';
import { authApi } from '../api';
import { useSession } from '../store/session';

export function SessionBootstrap() {
  const token = useSession((state) => state.token);
  const setSession = useSession((state) => state.setSession);
  const clear = useSession((state) => state.clear);
  useEffect(() => {
    if (!token) return;
    void authApi.me().then((user) => setSession(token, user)).catch(clear);
  }, [clear, setSession, token]);
  return null;
}
