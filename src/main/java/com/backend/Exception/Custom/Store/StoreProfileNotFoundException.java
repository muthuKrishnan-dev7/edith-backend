package com.backend.Exception.Custom.Store;

public class StoreProfileNotFoundException extends RuntimeException{

    public StoreProfileNotFoundException(){
        super("Store Profile not found");
    }

}
