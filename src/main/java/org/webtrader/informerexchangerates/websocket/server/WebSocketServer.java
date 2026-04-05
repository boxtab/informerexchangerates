package org.webtrader.informerexchangerates.websocket.server;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import java.net.InetSocketAddress;
import org.webtrader.informerexchangerates.config.Config;

public class WebSocketServer extends org.java_websocket.server.WebSocketServer
{
    final protected static String HOST       = Config.getConfig().getProperty( "WEBSOCKETSERVER_HOST" );
    final protected static int PORT_CUNSUMER = Integer.parseInt( Config.getConfig().getProperty( "WEBSOCKETSERVER_PORT" ) );

    final private WebSocketServerObserver observer;

    public WebSocketServer( WebSocketServerObserver observer )
    {
        super( new InetSocketAddress( HOST, PORT_CUNSUMER ) );

        this.observer = observer;
    }

    @Override
    public void onOpen( WebSocket webSocket, ClientHandshake clientHandshake )
    {
        this.observer.onClientConnect( webSocket, clientHandshake );
    }

    @Override
    public void onClose( WebSocket webSocket, int closeCode, String closeReason, boolean isClosedRemotely )
    {
        this.observer.onClientConnectionClose( webSocket, closeCode, closeReason, isClosedRemotely );
    }

    @Override
    public void onMessage( WebSocket webSocket, String message )
    {
        this.observer.onClientMessageRecieve( webSocket, message );
    }

    @Override
    public void onError( WebSocket webSocket, Exception e )
    {
        this.observer.onClientConnectionError( webSocket, e );
    }

    @Override
    public void onStart()
    {
        this.observer.onWebSocketServerStart( this );
    }
}
