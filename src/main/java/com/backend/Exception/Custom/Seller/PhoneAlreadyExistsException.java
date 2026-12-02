package com.backend.Exception.Custom.Seller;

public class PhoneAlreadyExistsException extends RuntimeException{
    public PhoneAlreadyExistsException(){
        super("Registered Phone already exists, use different PhoneNumber.");
    }
}
