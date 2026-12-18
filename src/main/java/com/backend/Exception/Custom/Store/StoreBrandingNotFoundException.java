package com.backend.Exception.Custom.Store;

public class StoreBrandingNotFoundException  extends RuntimeException{
    public StoreBrandingNotFoundException(){
        super("Store branding not found");
    }
}
