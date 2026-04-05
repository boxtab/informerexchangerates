package org.webtrader.informerexchangerates.exchangerate;

public interface ExchangeRateReciever
{
    void onExchangeRateRecieve( ExchangeRate exchangeRate );

    void onDownloadError( Exception e );
}
