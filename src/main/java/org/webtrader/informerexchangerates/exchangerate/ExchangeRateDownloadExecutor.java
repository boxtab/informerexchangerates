package org.webtrader.informerexchangerates.exchangerate;

import java.util.Timer;
import java.util.TimerTask;

public class ExchangeRateDownloadExecutor
{
    /**
     * https://openexchangerates.org/signup
     * 
     * Our popular Free Plan provides hourly updates (with base currency USD) and up to 1,000 requests/month
     */
    final private long RESTART_INTERVAL_SECONDS_PER_ONE_APP_ID = 3600;

    final private ExchangeRateDownloader exchangeRateDownloader;

    public ExchangeRateDownloadExecutor( ExchangeRateDownloader exchangeRateDownloader )
    {
        this.exchangeRateDownloader = exchangeRateDownloader;
    }

    public void start()
    {
        this.startDownload();
    }

    private void startDownload()
    {
        this.exchangeRateDownloader.download();
        this.restartDownload();
    }

    private void restartDownload()
    {
        Timer timer    = new Timer();
        TimerTask task = new TimerTask()
        {
            @Override
            public void run()
            {
                startDownload();
            }
        };

        timer.schedule( task, this.getRestartIntervalSeconds() * 1000 );
    }

    private long getRestartIntervalSeconds()
    {
        return RESTART_INTERVAL_SECONDS_PER_ONE_APP_ID / this.exchangeRateDownloader.getAppIdRegistry().getCount();
    }
}
