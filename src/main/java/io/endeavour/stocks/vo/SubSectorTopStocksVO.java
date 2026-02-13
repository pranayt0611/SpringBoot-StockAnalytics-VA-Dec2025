package io.endeavour.stocks.vo;

import java.util.List;

public class SubSectorTopStocksVO {
    private Integer subSectorID;
    private String subSectorName;
    private String sectorName;
    private List<TopStockReturnVO> topStocks;

    public Integer getSubSectorID() { return subSectorID; }
    public void setSubSectorID(Integer subSectorID) { this.subSectorID = subSectorID; }

    public String getSubSectorName() { return subSectorName; }
    public void setSubSectorName(String subSectorName) { this.subSectorName = subSectorName; }

    public String getSectorName() { return sectorName; }
    public void setSectorName(String sectorName) { this.sectorName = sectorName; }

    public List<TopStockReturnVO> getTopStocks() { return topStocks; }
    public void setTopStocks(List<TopStockReturnVO> topStocks) { this.topStocks = topStocks; }
}