package com.backend.Exception.Custom.Store;

public class StorePolicyNotFoundException extends RuntimeException{

    public StorePolicyNotFoundException(){
        super("Store Policy not found");
    }

}
