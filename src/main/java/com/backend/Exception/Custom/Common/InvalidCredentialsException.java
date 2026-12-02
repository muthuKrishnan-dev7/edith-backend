package com.backend.Exception.Custom.Common;

// ========= For both user and seller login purpose ==========
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Invalid email/phone or password");
    }
}