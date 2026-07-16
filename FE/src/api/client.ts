import axios from 'axios';
import { useSession } from '../store/session';
export const api = axios.create({ baseURL: import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api', headers: { 'Content-Type': 'application/json' } });
export const assetUrl = (url: string): string => /^https?:\/\//i.test(url) || url.startsWith('data:') ? url : `${String(api.defaults.baseURL).replace(/\/api$/, '')}${url.startsWith('/') ? url : `/${url}`}`;
api.interceptors.request.use((config) => { const token = useSession.getState().token; if (token) config.headers.Authorization = `Bearer ${token}`; return config; });
api.interceptors.response.use((response) => response, (error: unknown) => { if (axios.isAxiosError(error) && error.response?.status === 401) useSession.getState().clear(); return Promise.reject(error); });
export const body = <T>(request: Promise<{ data: T }>) => request.then((response) => response.data);
