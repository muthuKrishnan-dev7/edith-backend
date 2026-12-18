package com.backend.Exception.Custom.User;

public class InvalidOtpException extends RuntimeException {
    public InvalidOtpException(String message) { super(message); }
}