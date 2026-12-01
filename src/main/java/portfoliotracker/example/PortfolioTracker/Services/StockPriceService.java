package portfoliotracker.example.PortfolioTracker.Services;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import portfoliotracker.example.PortfolioTracker.Utils.SecurityConstrains;

@Service
public class StockPriceService {
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public StockPriceService(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public Double getCurrentPrice(String ticker) {
        String url = String.format("%s?function=GLOBAL_QUOTE&symbol=%s&apikey=%s", SecurityConstrains.BASE_URL, ticker, SecurityConstrains.API_KEY);
        try {
            String response = restTemplate.getForObject(url, String.class);

            JsonNode root = objectMapper.readTree(response);
            JsonNode globalQuoteNode = root.path("Global Quote");

            String price = globalQuoteNode.path("05. price").asText();

            if (price.isBlank()) {
                // Alpha Vantage returns no "Global Quote" when the API key is rate limited
                // (free tier: 25 requests/day, 5/minute) or the symbol is unknown.
                String reason = root.path("Information").asText(
                        root.path("Note").asText(
                                root.path("Error Message").asText("no quote returned")));
                throw new IllegalStateException("No price for " + ticker + ": " + reason);
            }

            return Double.parseDouble(price);
        } catch (Exception e) {
            throw new RuntimeException("Error fetching stock price for " + ticker, e);
        }
    }
}
