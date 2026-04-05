package org.webtrader.informerexchangerates.exchangerate;

import org.json.JSONObject;

class ExchangeRateJSONEncoder
{
    public JSONObject encode( ExchangeRate exchangeRate )
    {
        JSONObject encodedRate = new JSONObject();

        encodedRate.put(
            exchangeRate.getSymbolBase() + "/" + exchangeRate.getSymbolQuote(),
            exchangeRate.getValue()
        );

        return encodedRate;
    }
}
