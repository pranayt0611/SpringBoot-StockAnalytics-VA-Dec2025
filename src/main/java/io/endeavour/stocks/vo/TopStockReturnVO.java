package io.endeavour.stocks.vo;

import java.math.BigDecimal;

public class TopStockReturnVO {
    private String tickerSymbol;
    private String tickerName;
    private BigDecimal cumulativeReturn;

    public String getTickerSymbol() { return tickerSymbol; }
    public void setTickerSymbol(String tickerSymbol) { this.tickerSymbol = tickerSymbol; }

    public String getTickerName() { return tickerName; }
    public void setTickerName(String tickerName) { this.tickerName = tickerName; }

    public BigDecimal getCumulativeReturn() { return cumulativeReturn; }
    public void setCumulativeReturn(BigDecimal cumulativeReturn) { this.cumulativeReturn = cumulativeReturn; }
}