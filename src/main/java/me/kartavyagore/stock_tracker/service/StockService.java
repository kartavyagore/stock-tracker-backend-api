package me.kartavyagore.stock_tracker.service;

import jakarta.transaction.Transactional;
import me.kartavyagore.stock_tracker.dto.*;
import me.kartavyagore.stock_tracker.entity.FavouriteStock;
import me.kartavyagore.stock_tracker.exception.FavouriteAlreadyExistsException;
import me.kartavyagore.stock_tracker.repo.FavouriteStockRepo;
import org.springframework.stereotype.Service;

import me.kartavyagore.stock_tracker.client.StockClient;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StockService {
	
	
	private StockClient stockClient;
    private FavouriteStockRepo favouritesRepo;
	
	
	
	public StockService(StockClient stockClient,FavouriteStockRepo favouritesRepo) {
		super();
		this.stockClient = stockClient;
        this.favouritesRepo = favouritesRepo;
	}


	public StockResponse getStockForSymbol(final String stockSymbol){
		final AlphaVantageResponse response =  stockClient.getStockQuote(stockSymbol);

		return StockResponse.builder()
				.symbol(response.globalQuote().symbol())
				.price(Double.parseDouble(response.globalQuote().price()))
				.lastUpdated(response.globalQuote().lastTradingDay())
				.build();
	}

    public StockOverviewResponse getStockOverviewForSymbol(final String symbol){
        return stockClient.getStockOverview(symbol);
    }

    public List<DailyStockResponse> getHistory(String symbol, int days) {
        StockHistoryResponse response = stockClient.getStockHistory(symbol);

        return response.timeSeries().entrySet().stream()
                .limit(days)
                .map(entry -> {
                    var date = entry.getKey();
                    var daily = entry.getValue();
                    return new DailyStockResponse(
                            date,
                            Double.parseDouble(daily.open()),
                            Double.parseDouble(daily.close()),
                            Double.parseDouble(daily.high()),
                            Double.parseDouble(daily.low()),
                            Long.parseLong(daily.volume())
                    );
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public FavouriteStock addFavourite(final String symbol) {
        if(favouritesRepo.existsBySymbol(symbol))
            throw new FavouriteAlreadyExistsException(symbol);

        FavouriteStock fav = FavouriteStock.builder()
                .symbol(symbol)
                .build();
        return favouritesRepo.save(fav);
    }

    public List<StockResponse> getFavouritesWithLivePrices() {
        List<FavouriteStock> favourites = favouritesRepo.findAll();

        return favourites.stream()
                .map(fav-> getStockForSymbol(fav.getSymbol()))
                .collect(Collectors.toList());
    }
}
