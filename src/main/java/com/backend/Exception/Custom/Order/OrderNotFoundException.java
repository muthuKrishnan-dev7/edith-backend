package com.backend.Exception.Custom.Order;

public class OrderNotFoundException extends RuntimeException{

    public OrderNotFoundException(){
        super("Order not found");
    }

}
