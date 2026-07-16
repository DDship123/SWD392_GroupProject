import { useEffect } from 'react';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import type { Id, Message } from '../types/api';
import { useSession } from '../store/session';

export function useConversationSocket(conversationId: Id | undefined, onMessage: (message: Message) => void) {
  const token = useSession((state) => state.token);
  useEffect(() => {
    if (!conversationId || !token) return;
    const base = (import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api').replace(/\/api$/, '');
    const client = new Client({
      webSocketFactory: () => new SockJS(`${base}/ws`),
      connectHeaders: { Authorization: `Bearer ${token}` },
      reconnectDelay: 5000,
      onConnect: () => client.subscribe(`/topic/conversations/${conversationId}`, (frame) => onMessage(JSON.parse(frame.body) as Message)),
    });
    client.activate();
    return () => { void client.deactivate(); };
  }, [conversationId, onMessage, token]);
}
