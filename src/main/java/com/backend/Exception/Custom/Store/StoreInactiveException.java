package com.backend.Exception.Custom.Store;

public class StoreInactiveException extends RuntimeException {

    public StoreInactiveException() {
        super("Store Inactive");
    }

}
