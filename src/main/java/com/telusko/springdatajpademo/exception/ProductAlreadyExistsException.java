package com.telusko.springdatajpademo.exception;

public class ProductAlreadyExistsException extends RuntimeException {

    public ProductAlreadyExistsException(String errorMessage) {
        super(errorMessage);
    }
}
