package com.backend.Exception.Custom.User;

public class SessionExpiredException extends RuntimeException {
    public SessionExpiredException() { super("Session expired. Please login again."); }
}