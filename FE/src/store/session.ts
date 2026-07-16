import { create } from 'zustand';
import type { User } from '../types/api';
interface SessionState { token: string | null; user: User | null; setSession: (token: string, user: User) => void; clear: () => void }
const key = 'sportbike.session';
const stored = (): { token: string | null; user: User | null } => { try { return JSON.parse(localStorage.getItem(key) ?? 'null') ?? { token: null, user: null }; } catch { return { token: null, user: null }; } };
const initial = stored();
export const useSession = create<SessionState>((set) => ({ token: initial.token, user: initial.user, setSession: (token, user) => { localStorage.setItem(key, JSON.stringify({ token, user })); set({ token, user }); }, clear: () => { localStorage.removeItem(key); set({ token: null, user: null }); } }));
