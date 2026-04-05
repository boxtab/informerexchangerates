package org.webtrader.informerexchangerates;

import org.webtrader.informerexchangerates.exchangerate.ExchangeRateInformer;

public class Main
{
    public static void main(String[] args)
    {
        ExchangeRateInformer exchangeRateInformer
                = new ExchangeRateInformer();

        exchangeRateInformer.start();
    }
}
