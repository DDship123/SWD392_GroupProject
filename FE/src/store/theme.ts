import { create } from 'zustand';

type Theme = 'light' | 'dark';
interface ThemeState { theme: Theme; toggle: () => void }
const stored = localStorage.getItem('sportbike.theme');
export const useTheme = create<ThemeState>((set) => ({
  theme: stored === 'dark' ? 'dark' : 'light',
  toggle: () => set((state) => { const theme: Theme = state.theme === 'light' ? 'dark' : 'light'; localStorage.setItem('sportbike.theme', theme); return { theme }; }),
}));
