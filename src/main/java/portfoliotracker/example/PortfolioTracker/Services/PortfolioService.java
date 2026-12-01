package portfoliotracker.example.PortfolioTracker.Services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import portfoliotracker.example.PortfolioTracker.DTO.PortfolioDTO;
import portfoliotracker.example.PortfolioTracker.Models.Stock;
import portfoliotracker.example.PortfolioTracker.Repository.StockRepository;

@Service
public class PortfolioService {

    private static final Logger log = LoggerFactory.getLogger(PortfolioService.class);

    @Autowired
    private StockRepository stockRepository;

    @Autowired
    private StockPriceService stockPriceService;

    public PortfolioDTO getPortfolioMetrics(String email) {
        List<Stock> stocks = stockRepository.findByUserEmail(email);
        double totalValue = 0.0;
        Stock topStock = null;
        double topPerformance = Double.NEGATIVE_INFINITY;
        Map<String, Double> distribution = new HashMap<>();
        Map<String, Double> profitAndLoss = new HashMap<>();

        for (Stock stock : stocks) {
            double currentPrice;
            try {
                currentPrice = stockPriceService.getCurrentPrice(stock.getTicker());
            } catch (RuntimeException e) {
                // Keep the dashboard usable when a quote is unavailable
                // (rate limit, network hiccup, delisted symbol).
                log.warn("Falling back to buy price for {}: {}", stock.getTicker(), e.getMessage());
                currentPrice = stock.getBuyPrice();
            }
            double stockValue = currentPrice * stock.getQuantity();
            totalValue += stockValue;

            double performance = currentPrice - stock.getBuyPrice();
            if (performance > topPerformance) {
                topPerformance = performance;
                topStock = stock;
            }

            distribution.put(stock.getTicker(), stockValue);

            double pAndL = (currentPrice - stock.getBuyPrice()) * stock.getQuantity();
            profitAndLoss.put(stock.getTicker(), pAndL);
        }

        double finalTotalValue = totalValue;

        if (finalTotalValue > 0) {
            distribution.replaceAll((ticker, value) -> (value / finalTotalValue) * 100);
        }

        return new PortfolioDTO(totalValue, topStock, distribution,profitAndLoss);
    }
}
