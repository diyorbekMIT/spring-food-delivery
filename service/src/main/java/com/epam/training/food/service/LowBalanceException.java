package com.epam.training.food.service;

public class LowBalanceException extends RuntimeException {
    public LowBalanceException(String message) {
        super(message);
    }

    public LowBalanceException(String message, Throwable cause) {
        super(message, cause);
    }
}

