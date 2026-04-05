package org.webtrader.informerexchangerates.websocket.server;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;

public interface WebSocketServerObserver
{
    void onWebSocketServerStart( WebSocketServer webSocketServer );
    void onClientConnect( WebSocket webSocket, ClientHandshake clientHandshake );
    void onClientMessageRecieve( WebSocket webSocket, String message );
    void onClientConnectionClose( WebSocket webSocket, int closeCode, String closeReason, boolean isClosedRemotely );
    void onClientConnectionError( WebSocket webSocket, Exception e );
}
