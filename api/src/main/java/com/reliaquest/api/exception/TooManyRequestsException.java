package com.reliaquest.api.exception;

public class TooManyRequestsException extends RuntimeException {
    public TooManyRequestsException(String s) {
        super(s);
    }
}
