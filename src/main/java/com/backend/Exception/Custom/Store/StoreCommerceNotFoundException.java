package com.backend.Exception.Custom.Store;

public class StoreCommerceNotFoundException extends RuntimeException{

    public StoreCommerceNotFoundException(){
        super("Store Commerce not found");
    }

}
