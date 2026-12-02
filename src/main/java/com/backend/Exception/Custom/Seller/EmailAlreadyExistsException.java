package com.backend.Exception.Custom.Seller;

public class EmailAlreadyExistsException extends RuntimeException{
    public EmailAlreadyExistsException(){
        super("Registered Email already exists, use different email.");
    }
}
