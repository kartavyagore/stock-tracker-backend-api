package me.kartavyagore.stock_tracker.exception;

public class FavouriteAlreadyExistsException extends RuntimeException{

    public FavouriteAlreadyExistsException(String symbol){
        super(
                "Symbol already saved as a favourite "+symbol
        );
    }
}
