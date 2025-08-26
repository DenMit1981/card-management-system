package com.example.bankcards.exception;

public class WrongPasswordException extends RuntimeException {

    public WrongPasswordException(String msg) {
        super(msg);
    }
}
