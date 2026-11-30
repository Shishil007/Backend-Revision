package com.telusko.springdatajpademo.exception;

public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(String errorMessage) {
        super(errorMessage);
    }
}
