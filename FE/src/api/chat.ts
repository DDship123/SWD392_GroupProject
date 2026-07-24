import { get, post } from './client';

export async function getConversations() {
  return get('/api/conversations');
}

export async function getMessages(conversationId: string | number, query: Record<string, any> = {}) {
  const params = new URLSearchParams();
  Object.entries(query).forEach(([k, v]) => params.append(k, String(v)));
  return get(`/api/conversations/${conversationId}/messages?${params.toString()}`);
}

export async function sendMessage(conversationId: string | number, payload: any) {
  return post(`/api/conversations/${conversationId}/messages`, payload);
}
