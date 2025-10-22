package me.kartavyagore.stock_tracker.repo;

import me.kartavyagore.stock_tracker.entity.FavouriteStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FavouriteStockRepo extends JpaRepository<FavouriteStock, Long> {

    boolean existsBySymbol(String symbol);
}
