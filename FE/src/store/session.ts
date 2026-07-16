import { create } from 'zustand';
import type { User } from '../types/api';
interface SessionState { token: string | null; user: User | null; setSession: (token: string, user: User | null) => void; clear: () => void }
const key = 'sportbike.session';
const stored = (): { token: string | null; user: User | null } => {
	if (typeof window === 'undefined' || typeof window.localStorage === 'undefined') {
		return { token: null, user: null };
	}
	try {
		const raw = localStorage.getItem(key);
		if (!raw) return { token: null, user: null };
		const parsed = JSON.parse(raw);
		return parsed ?? { token: null, user: null };
	} catch {
		return { token: null, user: null };
	}
};
const initial = stored();
export const useSession = create<SessionState>((set) => ({
	token: initial.token,
	user: initial.user,
	setSession: (token, user) => {
		if (typeof window !== 'undefined' && typeof window.localStorage !== 'undefined') {
			try { localStorage.setItem(key, JSON.stringify({ token, user })); } catch {}
		}
		set({ token, user });
	},
	clear: () => {
		if (typeof window !== 'undefined' && typeof window.localStorage !== 'undefined') {
			try { localStorage.removeItem(key); } catch {}
		}
		set({ token: null, user: null });
	},
}));
