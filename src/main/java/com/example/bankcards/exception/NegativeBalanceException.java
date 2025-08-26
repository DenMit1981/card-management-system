package com.example.bankcards.exception;

public class NegativeBalanceException extends RuntimeException {

    public NegativeBalanceException() {
        super("Initial balance must be greater than zero");
    }
}
