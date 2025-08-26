package com.example.bankcards.exception;

public class CardTransferNotFoundException extends RuntimeException {

    public CardTransferNotFoundException() {
        super("Transfer not found");
    }
}
