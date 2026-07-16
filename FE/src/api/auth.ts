import { post, get } from './client';
import { AuthResponse, UserDto } from './types';

export async function login(email: string, password: string): Promise<AuthResponse> {
  return post<AuthResponse>('/api/auth/login', { email, password });
}

export async function register(payload: { email: string; password: string; fullName?: string; role?: string }): Promise<AuthResponse> {
  return post<AuthResponse>('/api/auth/register', payload);
}

export async function getMe(): Promise<UserDto> {
  return get<UserDto>('/api/auth/me');
}

export function logout() {
  window.localStorage.removeItem('token');
}

