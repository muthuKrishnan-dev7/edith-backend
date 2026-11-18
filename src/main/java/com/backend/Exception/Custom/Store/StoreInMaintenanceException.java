package com.backend.Exception.Custom.Store;

public class StoreInMaintenanceException extends RuntimeException{

    public StoreInMaintenanceException(){
        super("We Sorry for the Inconvinient. The Store is in Maintenance ! We will back soon.");
    }

}
