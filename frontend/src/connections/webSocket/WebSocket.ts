import { useCallback, useEffect, useRef } from 'react';
import { UseWebSocketOptions } from './WebSocketTypes';

interface UseWebSocketProps {
    url: string;
    options: UseWebSocketOptions;
}

const defaultOptions: UseWebSocketOptions = {
    onMessage: () => {},
    onOpen: () => {},
    onClose: () => {},
    reconnect: true,
};

/**
 * Custom useWebSocket hook. See https://websocket.org/guides/frameworks/react/#custom-hook-usewebsocket, adapted for
 * typed React.
 */
function useWebSocket({ url, options = defaultOptions }: UseWebSocketProps) {
    const { onMessage, onOpen, onClose, reconnect } = options;

    // Use a ref so that connect doesn't change identity after re-renders.
    const callbacksRef = useRef({ onMessage, onOpen, onClose });
    useEffect(() => {
        callbacksRef.current = { onMessage, onOpen, onClose };
    });

    const wsRef = useRef<WebSocket | null>(null);
    const reconnectTimer = useRef<number | undefined>(undefined);
    const attemptRef = useRef(0);

    const connect = useCallback(() => {
        const socket = new WebSocket(url);
        wsRef.current = socket;

        socket.onopen = () => {
            attemptRef.current = 0;
            callbacksRef.current.onOpen?.();
        };

        socket.onmessage = (event) => {
            callbacksRef.current.onMessage?.(JSON.parse(event.data));
        };

        socket.onclose = (event) => {
            callbacksRef.current?.onClose(event);
            if (reconnect && event.code !== 1000) {
                scheduleReconnect();
            }
        };

        socket.onerror = () => socket.close();
    }, [url, reconnect]);

    const scheduleReconnect = useCallback(() => {
        const attempt = attemptRef.current;
        if (attempt >= 10) return; // stop after 10 attempts

        const baseDelay = Math.min(1000 * 2 ** attempt, 30000);
        const jitter = Math.random() * 1000;
        const delay = baseDelay + jitter;

        reconnectTimer.current = setTimeout(() => {
            attemptRef.current += 1;
            connect();
        }, delay);
    }, [connect]);

    useEffect(() => {
        connect();
        return () => {
            clearTimeout(reconnectTimer.current);
            wsRef.current?.close(1000, 'hook cleanup');
        };
    }, [connect]);

    const send = useCallback((data: unknown) => {
        if (wsRef.current?.readyState === WebSocket.OPEN) {
            wsRef.current.send(JSON.stringify(data));
        }
    }, []);

    return { send, wsRef };
}

export { useWebSocket };
