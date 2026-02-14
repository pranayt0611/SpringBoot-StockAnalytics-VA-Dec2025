package io.endeavour.stocks.service;

import io.endeavour.stocks.StockException;
import io.endeavour.stocks.dao.PriceHistoryDAO;
import io.endeavour.stocks.dao.StockFundamentalsDAO;
import io.endeavour.stocks.entity.stocks.Sector;
import io.endeavour.stocks.entity.stocks.StockFundamentals;
import io.endeavour.stocks.entity.stocks.StocksPriceHistory;
import io.endeavour.stocks.entity.stocks.StocksPriceHistoryPK;
import io.endeavour.stocks.remote.StockCalculationsClient;
import io.endeavour.stocks.remote.vo.CumulativeReturnRequestVO;
import io.endeavour.stocks.remote.vo.CumulativeReturnResponseVO;
import io.endeavour.stocks.repository.stocks.SectorRepository;
import io.endeavour.stocks.repository.stocks.StockFundamentalsRepository;
import io.endeavour.stocks.repository.stocks.StocksPriceHistoryRepository;
import io.endeavour.stocks.vo.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MarketAnalyticsService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MarketAnalyticsService.class);

    private final PriceHistoryDAO priceHistoryDAO;
    private final StockFundamentalsDAO stockFundamentalsDAO;
    private final StockFundamentalsRepository stockFundamentalsRepository;
    private final SectorRepository sectorRepository;
    private final StocksPriceHistoryRepository stocksPriceHistoryRepository;
    private final StockCalculationsClient stockCalculationsClient;

    @Autowired //Constructor autowiring
    public MarketAnalyticsService(PriceHistoryDAO priceHistoryDAO,
                                  StockFundamentalsDAO stockFundamentalsDAO,
                                  StockFundamentalsRepository stockFundamentalsRepository,
                                  SectorRepository sectorRepository,
                                  StocksPriceHistoryRepository stocksPriceHistoryRepository,
                                  StockCalculationsClient stockCalculationsClient) {
        this.priceHistoryDAO = priceHistoryDAO;
        this.stockFundamentalsDAO = stockFundamentalsDAO;
        this.stockFundamentalsRepository = stockFundamentalsRepository;
        this.sectorRepository = sectorRepository;
        this.stocksPriceHistoryRepository = stocksPriceHistoryRepository;
        this.stockCalculationsClient = stockCalculationsClient;
    }

    public List<StockPriceHistoryVO> getSinglePriceHistory(String tickerSymbol,
                                                           LocalDate fromDate,
                                                           LocalDate toDate,
                                                           Optional<String> sortColumn,
                                                           Optional<String> sortOrder) {

        String sortColumnString = sortColumn.orElse("TRADINGDATE");
        String sortOrderString = sortOrder.orElse("ASC");

        Comparator<StockPriceHistoryVO> sortComparator = switch (sortColumnString.toUpperCase()) {
            case "TRADINGDATE" -> Comparator.comparing(StockPriceHistoryVO::getTradingDate);
            case "OPENPRICE" -> Comparator.comparing(StockPriceHistoryVO::getOpenPrice);
            case "CLOSEPRICE" -> Comparator.comparing(StockPriceHistoryVO::getClosePrice);
            case "HIGHPRICE" -> Comparator.comparing(StockPriceHistoryVO::getHighPrice);
            case "LOWPRICE" -> Comparator.comparing(StockPriceHistoryVO::getLowPrice);
            case "TICKERSYMBOL" -> Comparator.comparing(StockPriceHistoryVO::getTickerSymbol);
            default -> throw new IllegalStateException(
                    "Unexpected Column value entered " + sortColumnString.toUpperCase()
            );
        };

        //If sortOrder is desc, reverse the comparator
        if (sortOrderString.equalsIgnoreCase("DESC")) {
            sortComparator = sortComparator.reversed();
        }

        // Null-safe: DAO might return null
        List<StockPriceHistoryVO> priceHistoryList = Optional
                .ofNullable(priceHistoryDAO.getSingleStockPriceHistory(tickerSymbol, fromDate, toDate))
                .orElseGet(ArrayList::new);

        priceHistoryList.sort(sortComparator);
        return priceHistoryList;
    }

    public List<StockPriceHistoryVO> getMultiplePriceHistory(List<String> tickersList, LocalDate fromDate, LocalDate toDate) {
        return priceHistoryDAO.getMultiplePriceHistory(tickersList, fromDate, toDate);
    }

    public List<StockFundamentalsWithNamesVO> getAllStockFundamentalsWithNames() {
        return stockFundamentalsDAO.getAllStockFundamentalsWithNames()
                .stream()
                .sorted(Comparator.comparing(StockFundamentalsWithNamesVO::getTickerName))
                .toList();
    }

    public List<StockFundamentals> getAllStockFundamentalsJPA() {
        List<StockFundamentals> stocksList = stockFundamentalsRepository.findAll();
        Collections.sort(stocksList);
        return stocksList;
    }

    public List<Sector> getAllSectorsJPA() {
        return sectorRepository.findAll();
    }

    public List<StockFundamentals> getStockFundamentalsForSector(int sectorID) {
        return stockFundamentalsRepository.findBySector_SectorID(sectorID);
    }

    public Optional<StocksPriceHistory> getSpecificStockPriceHistory(String tickerSymbol, LocalDate tradingDate) {

        StocksPriceHistoryPK priceHistoryPK = new StocksPriceHistoryPK();
        priceHistoryPK.setTickerSymbol(tickerSymbol);
        priceHistoryPK.setTradingDate(tradingDate);

        return stocksPriceHistoryRepository.findById(priceHistoryPK);
    }

    public List<TopStockBySectorVO> getTopStockForEachSector() {
        List<TopStockBySectorVO> topStockForEachSectorList = stockFundamentalsRepository.getTopStockForEachSector();
        topStockForEachSectorList.sort(Comparator.comparing(TopStockBySectorVO::getSectorName));
        return topStockForEachSectorList;
    }

    public List<SectorVO> getTop3StockForEachSector() {
        List<TopStockBySectorVO> topStocksForEachSectorList = stockFundamentalsRepository.getTop3StocksForEachSector();

        List<SectorVO> finalOutputList = new ArrayList<>();

        Map<String, List<TopStockBySectorVO>> stocksListBySectorNameMap = topStocksForEachSectorList.stream()
                .collect(Collectors.groupingBy(TopStockBySectorVO::getSectorName));

        stocksListBySectorNameMap.forEach((sectorName, stocksList) -> {
            SectorVO sectorVO = new SectorVO();
            sectorVO.setSectorName(sectorName);

            List<StockVO> topStocksList = new ArrayList<>();

            stocksList.forEach(eachStock -> {
                sectorVO.setSectorID(eachStock.getSectorID());

                StockVO stockVO = new StockVO();
                stockVO.setTickerName(eachStock.getTickerName());
                stockVO.setTickerSymbol(eachStock.getTickerSymbol());
                stockVO.setMarketCap(eachStock.getMarketCap());
                topStocksList.add(stockVO);
            });

            sectorVO.setTopStocks(topStocksList);
            finalOutputList.add(sectorVO);
        });

        finalOutputList.sort(Comparator.comparing(SectorVO::getSectorName));
        return finalOutputList;
    }

    public FundamentalVO getFundamentalPriceHistory(String tickerSymbol, LocalDate startDate, LocalDate endDate) {
        List<FundamentalsPriceHistoryVO> fundamentalPriceHistoryList =
                stocksPriceHistoryRepository.getFundamentalPriceHistory(startDate, endDate, tickerSymbol);

        FundamentalVO fundamentalVO = new FundamentalVO();
        List<TradingHistoryVO> tradingHistoryVOList = new ArrayList<>();

        fundamentalPriceHistoryList.forEach(eachPriceHistoryRecord -> {

            fundamentalVO.setTickerSymbol(eachPriceHistoryRecord.getTickerSymbol());
            fundamentalVO.setTickerName(eachPriceHistoryRecord.getTickerName());
            fundamentalVO.setMarketCap(eachPriceHistoryRecord.getMarketCap());
            fundamentalVO.setCurrentRatio(eachPriceHistoryRecord.getCurrentRatio());

            TradingHistoryVO tradingHistoryVO = new TradingHistoryVO();
            tradingHistoryVO.setTradingDate(eachPriceHistoryRecord.getTradingDate());
            tradingHistoryVO.setOpenPrice(eachPriceHistoryRecord.getOpenPrice());
            tradingHistoryVO.setClosePrice(eachPriceHistoryRecord.getClosePrice());
            tradingHistoryVO.setHighPrice(eachPriceHistoryRecord.getHighPrice());
            tradingHistoryVO.setLowPrice(eachPriceHistoryRecord.getLowPrice());

            tradingHistoryVOList.add(tradingHistoryVO);
        });

        fundamentalVO.setTradingHistory(tradingHistoryVOList);

        // Order priceHistory data for that stock by Trading Date desc
        fundamentalVO.getTradingHistory()
                .sort(Comparator.comparing(TradingHistoryVO::getTradingDate).reversed());

        return fundamentalVO;
    }

    public List<StockFundamentals> getTopNStocksNativeSQL(int num) {
        return stockFundamentalsRepository.getTopNStocksSQL(num);
    }

    public List<StockFundamentals> getTopNStocksJPQL(int num) {
        return stockFundamentalsDAO.getTopNStocksJPQL(num);
    }

    public List<StockFundamentals> getTopNStocksCriteria(int num) {
        return stockFundamentalsDAO.getTopNStocksCriteriaAPI(num);
    }

    public List<StockFundamentals> getNonNullCurrentRatioStocks() {
        return stockFundamentalsRepository.getNonNullCurrentRatioStocks();
    }

    public List<StockFundamentals> getTopNPerformingStocks(LocalDate fromDate, LocalDate toDate, int num) {
        List<StockFundamentals> allStocksList = getAllStocksWithCumulativeReturn(fromDate, toDate);

        return allStocksList.stream()
                .filter(stockFundamentals -> stockFundamentals.getCumulativeReturn() != null)
                .sorted(Comparator.comparing(StockFundamentals::getCumulativeReturn).reversed())
                .limit(num)
                .toList();
    }

    public List<SubSectorVO> getTopPerformingStocksEachSubSector(int num, LocalDate fromDate, LocalDate toDate) {
        List<StockFundamentals> allStocksWithCumulativeReturnList = getAllStocksWithCumulativeReturn(fromDate, toDate);

        Map<String, List<StockFundamentals>> stocksListBySubSectorNameMap = allStocksWithCumulativeReturnList.stream()
                .collect(Collectors.groupingBy(StockFundamentals::getSubSectorName));

        List<SubSectorVO> finalOutputList = new ArrayList<>();

        stocksListBySubSectorNameMap.forEach((subSectorName, stocksList) -> {

            List<StockFundamentals> topStocksList = stocksList.stream()
                    .filter(stockFundamentals -> stockFundamentals.getCumulativeReturn() != null)
                    .sorted(Comparator.comparing(StockFundamentals::getCumulativeReturn).reversed())
                    .limit(num)
                    .toList();

            SubSectorVO subSectorVO = new SubSectorVO();
            subSectorVO.setSubSectorName(subSectorName);

            List<StockVO> topStocks = new ArrayList<>();

            topStocksList.forEach(topStock -> {
                subSectorVO.setSubSectorID(topStock.getSubSectorID());
                subSectorVO.setSectorName(topStock.getSectorName());

                StockVO stockVO = new StockVO();
                stockVO.setTickerName(topStock.getTickerName());
                stockVO.setTickerSymbol(topStock.getTickerSymbol());
                stockVO.setCumulativeReturn(topStock.getCumulativeReturn());
                stockVO.setMarketCap(topStock.getMarketCap());
                topStocks.add(stockVO);
            });

            subSectorVO.setTopStocks(topStocks);
            finalOutputList.add(subSectorVO);
        });

        finalOutputList.sort(Comparator.comparing(SubSectorVO::getSubSectorName));
        return finalOutputList;
    }

    /**
     * Method that returns List of all Stock Fundamental entities along with their cumulative returns
     * for the requested time Period
     */
    private List<StockFundamentals> getAllStocksWithCumulativeReturn(LocalDate fromDate, LocalDate toDate) {
        List<StockFundamentals> allStocksList = stockFundamentalsRepository.findAll();

        List<String> allTickerSymbolsList = allStocksList.stream()
                .map(StockFundamentals::getTickerSymbol)
                .toList();

        LOGGER.info("Sent {} of stocks to the Cumulative Return endpoint of the Calculations API", allTickerSymbolsList.size());

        CumulativeReturnRequestVO requestVO = new CumulativeReturnRequestVO();
        requestVO.setTickers(allTickerSymbolsList);

        List<CumulativeReturnResponseVO> cumulativeReturnList =
                stockCalculationsClient.getCumulativeReturn(fromDate, toDate, requestVO);

        if (cumulativeReturnList == null || cumulativeReturnList.isEmpty()) {
            throw new StockException("Calculation API is down");
        }

        Map<String, BigDecimal> cumulativeReturnByTickerMap = cumulativeReturnList.stream()
                .filter(vo -> vo.getCumulativeReturn() != null)
                .collect(Collectors.toMap(
                        CumulativeReturnResponseVO::getTickerSymbol,
                        CumulativeReturnResponseVO::getCumulativeReturn
                ));

        LOGGER.info("Received cumulative Return response for {} stocks from the Calculations API", cumulativeReturnList.size());

        allStocksList.forEach(eachStock ->
                eachStock.setCumulativeReturn(cumulativeReturnByTickerMap.get(eachStock.getTickerSymbol()))
        );

        return allStocksList;
    }
}