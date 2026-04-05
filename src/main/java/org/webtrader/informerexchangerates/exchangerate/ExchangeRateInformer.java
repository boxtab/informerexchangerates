package org.webtrader.informerexchangerates.exchangerate;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.json.JSONObject;
import org.webtrader.informerexchangerates.websocket.server.WebSocketServer;
import org.webtrader.informerexchangerates.websocket.server.WebSocketServerObserver;
import org.webtrader.informerexchangerates.log.Log;

public class ExchangeRateInformer implements WebSocketServerObserver, ExchangeRateReciever
{
    final private WebSocketServer webSocketServer;
    final private ExchangeRateDownloadExecutor exchangeRateDownloadExecutor;
    final private ExchangeRateDatabaseLogger rateDatabaseLogger;
    final private ExchangeRateJSONEncoder exchangeRateJSONEncoder;

    public ExchangeRateInformer()
    {
        this.webSocketServer = new WebSocketServer( this );
        this.exchangeRateDownloadExecutor = new ExchangeRateDownloadExecutor(
                new ExchangeRateDownloader( this )
        );
        this.rateDatabaseLogger = new ExchangeRateDatabaseLogger();
        this.exchangeRateJSONEncoder = new ExchangeRateJSONEncoder();
    }

    public void start()
    {
        Log.write( "starting WebSocketServer "
                + webSocketServer.getAddress().getHostName() + ":" + webSocketServer.getPort() + "..." );

        try
        {
            this.webSocketServer.start();
        }
        catch( Exception e )
        {
            throw new RuntimeException( "unable to start webSocketServer", e );
        }

        Log.write( "starting rates downloader" );

        this.exchangeRateDownloadExecutor.start();
    }

    @Override
    public void onWebSocketServerStart( WebSocketServer webSocketServer )
    {
        Log.write( "web socket server started: "
                + this.webSocketServer.getAddress().getHostName() + ":" + this.webSocketServer.getPort() );
    }

    @Override
    public void onClientConnect( WebSocket webSocket, ClientHandshake clientHandshake )
    {
        Log.write( "client " + this.getClientAddress( webSocket ) + " connected" );
    }

    @Override
    public void onClientMessageRecieve( WebSocket webSocket, String message )
    {
        Log.write( "message received: " + message );
    }

    @Override
    public void onClientConnectionClose(
            WebSocket webSocket, int closeCode, String closeReason, boolean isClosedRemotely )
    {
        Log.write( "client disconnected" );
    }

    private String getClientAddress( WebSocket webSocket )
    {
        return webSocket.getRemoteSocketAddress().getAddress().getHostAddress()
                + ":" + webSocket.getRemoteSocketAddress().getPort();
    }

    @Override
    public void onClientConnectionError( WebSocket webSocket, Exception e )
    {
        Log.write( "client connection error: " + e.getMessage() );
    }

    @Override
    synchronized public void onExchangeRateRecieve( ExchangeRate exchangeRate )
    {
        this.rateDatabaseLogger.logExchangeRate( exchangeRate );
        this.webSocketServer.broadcast( this.encodeExchangeRate( exchangeRate ).toString() );
    }

    private JSONObject encodeExchangeRate( ExchangeRate exchangeRate )
    {
        return this.exchangeRateJSONEncoder.encode( exchangeRate );
    }

    @Override
    public void onDownloadError(Exception e) {
        Log.write("Import download error: " + e.getMessage());
    }
}
