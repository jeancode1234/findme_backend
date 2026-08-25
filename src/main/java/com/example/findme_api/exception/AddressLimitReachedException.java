package com.example.findme_api.exception;

public class AddressLimitReachedException extends RuntimeException {
    public AddressLimitReachedException(String message) {
        super(message);
    }
}
