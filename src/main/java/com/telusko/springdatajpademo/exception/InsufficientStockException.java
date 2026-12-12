package com.telusko.springdatajpademo.exception;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String errorMessage) {
        super(errorMessage);
    }
}
