package com.example.library.exception;

public class MemberBookLimitException extends RuntimeException {
    public MemberBookLimitException(String message) {
        super(message);
    }
}
