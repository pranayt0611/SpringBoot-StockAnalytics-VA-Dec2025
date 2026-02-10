package io.endeavour.stocks.service;

import io.endeavour.stocks.vo.PracticeVO;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class StockAnalyticsService {

    // later you will inject DAO or Repository here

    public List<PracticeVO> getTopMarketCapBySector(int topN) {
        return null; // placeholder for now
    }
}