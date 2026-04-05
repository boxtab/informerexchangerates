package org.webtrader.informerexchangerates.exchangerate;

public class ExchangeRate
{
    private String symbolBase;
    private String symbolQuote;
    private double value;

    public ExchangeRate( String symbolBase, String symbolQuote, double value )
    {
        this.symbolBase = symbolBase;
        this.symbolQuote = symbolQuote;
        this.value = value;
    }

    public String getSymbolBase()
    {
        return this.symbolBase;
    }

    public String getSymbolQuote()
    {
        return this.symbolQuote;
    }

    public double getValue()
    {
        return this.value;
    }
}
