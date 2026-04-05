package org.webtrader.informerexchangerates.exchangerate;

import org.json.JSONException;
import org.json.JSONObject;
import org.webtrader.informerexchangerates.config.Config;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ExchangeRateDownloader
{
    final private ExchangeRateReciever exchangeRateReciever;
    final private AppIdRegistry appIdRegistry;

    public ExchangeRateDownloader( ExchangeRateReciever exchangeRateReciever )
    {
        this.exchangeRateReciever = exchangeRateReciever;
        this.appIdRegistry = new AppIdRegistry();
    }

    public void download()
    {
        String data = this.readURL();

        JSONObject encodedData;

        try
        {
            encodedData = this.createJSONFromResponse( data );
        }
        catch( Exception e )
        {
            this.exchangeRateReciever.onDownloadError(e);

            return;
        }

        String symbolBase = encodedData.get( "base" ).toString();
        JSONObject exchangeRateList = (JSONObject) encodedData.get( "rates" );

        for( String symbolQuote : exchangeRateList.keySet() )
        {
            this.exchangeRateReciever.onExchangeRateRecieve(
                new ExchangeRate(
                    symbolBase,
                    symbolQuote,
                    exchangeRateList.getDouble( symbolQuote )
                )
            );
        }
    }

    private JSONObject createJSONFromResponse( String responseBody ) throws Exception
    {
        if( responseBody.isBlank() )
        {
            throw new Exception( "empty response from source" );
        }

        JSONObject encodedData;

        try
        {
            encodedData = new JSONObject( responseBody );
        }
        catch( JSONException e )
        {
            throw new Exception( "bad json in response" );
        }

        if( encodedData.has( "error" ) )
        {
            throw new Exception( encodedData.get( "status" ) + " " + encodedData.get( "message" ) );
        }

        if( encodedData.has( "base" ) != true )
        {
            throw new Exception( "key 'base' not found" );
        }

        if( encodedData.has( "rates" ) != true )
        {
            throw new Exception( "key 'rates' not found" );
        }

        return encodedData;
    }

    private String readURL()
    {
        Scanner URLReader;

        try
        {
            URLReader = new Scanner( new URL( this.createURL() ).openStream(), StandardCharsets.UTF_8 );
        }
        catch( Exception e )
        {
            throw new RuntimeException( "unable to create URL reader", e );
        }

        URLReader.useDelimiter( "\\A" );

        return URLReader.hasNext() ? URLReader.next() : "";
    }

    private String createURL()
    {
        String URL = Config.getConfig().getProperty( "OPENEXCHANGERATES_URL" );

        if( URL.endsWith( "/" ) == false )
        {
            URL += "/";
        }

        URL += "latest.json?app_id=" + this.getAppId();

        return URL;
    }

    private String getAppId()
    {
        return this.appIdRegistry.getNextAppId();
    }

    public AppIdRegistry getAppIdRegistry()
    {
        return this.appIdRegistry;
    }
}
