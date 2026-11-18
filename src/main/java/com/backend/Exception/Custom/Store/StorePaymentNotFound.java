package com.backend.Exception.Custom.Store;

public class StorePaymentNotFound extends RuntimeException{

    public StorePaymentNotFound(){
        super("Store Payment Not Found:");
    }

}
