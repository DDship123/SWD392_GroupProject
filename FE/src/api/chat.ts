import { get, post } from './client';

export async function getConversations() {
  return get('/api/chat/conversations');
}

export async function getMessages(conversationId: string | number) {
  return get(`/api/chat/${conversationId}/messages`);
}

export async function sendMessage(conversationId: string | number, payload: any) {
  return post(`/api/chat/${conversationId}/messages`, payload);
}
