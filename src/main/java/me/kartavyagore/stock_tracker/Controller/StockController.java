package me.kartavyagore.stock_tracker.Controller;

import me.kartavyagore.stock_tracker.dto.DailyStockResponse;
import me.kartavyagore.stock_tracker.dto.FavouriteStockRequest;
import me.kartavyagore.stock_tracker.dto.StockOverviewResponse;
import me.kartavyagore.stock_tracker.entity.FavouriteStock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import me.kartavyagore.stock_tracker.dto.StockResponse;
import me.kartavyagore.stock_tracker.service.StockService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/stocks")
public class StockController {
	
	private final StockService stockService;

	@Autowired
	public StockController(StockService stockService) {
		super();
		this.stockService = stockService;
	}
	
	@GetMapping("/{stockSymbol}")
	public StockResponse getStock(@PathVariable String stockSymbol) {
		return stockService.getStockForSymbol(stockSymbol.toUpperCase());
	}

    @GetMapping("/{stockSymbol}/overview")
    public StockOverviewResponse getStockOverview(@PathVariable String stockSymbol){
        return stockService.getStockOverviewForSymbol(stockSymbol.toUpperCase());
    }

    @GetMapping("/{symbol}/history")
    public List<DailyStockResponse> getStockHistory(@PathVariable String symbol, @RequestParam(defaultValue = "30") int days){
        return stockService.getHistory(symbol.toUpperCase(),days);
    }

    @PostMapping("/favourites")
    public ResponseEntity<FavouriteStock> saveFavouriteStock(@RequestBody FavouriteStockRequest req){
        final FavouriteStock saved = stockService.addFavourite(req.getSymbol());
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/favourites")
    public List<StockResponse> getFavouritesWithPrices(){
        return stockService.getFavouritesWithLivePrices();
    }
}
