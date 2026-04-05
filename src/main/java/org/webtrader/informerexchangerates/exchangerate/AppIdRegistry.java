package org.webtrader.informerexchangerates.exchangerate;

import org.webtrader.informerexchangerates.config.Config;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

public class AppIdRegistry
{
    private ArrayList<String> registry;
    private int currentIndex;

    public AppIdRegistry()
    {
        this.initAppIdList();
        this.initCurrentIndex();
    }

    private void initAppIdList()
    {
        this.registry = new ArrayList<>( Arrays.asList( this.getAppIdFromConfig().split( "," ) ) );

        if( this.registry.isEmpty() )
        {
            throw new RuntimeException( "empty AppId list" );
        }
    }

    private void initCurrentIndex()
    {
        Random randomGenerator = new Random();

        this.currentIndex = randomGenerator.nextInt( 0, this.registry.size() );
    }

    private String getAppIdFromConfig()
    {
        String appId = Config.getConfig().getProperty( "OPENEXCHANGERATES_APP_ID_LIST" );

        if( appId.isBlank() )
        {
            throw new RuntimeException( "empty config OPENEXCHANGERATES_APP_ID_LIST" );
        }

        return appId;
    }

    public int getCount()
    {
        return this.registry.size();
    }

    public String getNextAppId()
    {
        if( this.currentIndex >= this.registry.size() )
        {
            this.currentIndex = 0;
        }

        String appId = this.registry.get( this.currentIndex );

        this.currentIndex++;

        return appId;
    }
}
