package com.telusko.springdatajpademo.exception;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(String errorMsg) {
        super(errorMsg);
    }
}
