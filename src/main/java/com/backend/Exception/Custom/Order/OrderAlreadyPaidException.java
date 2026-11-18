package com.backend.Exception.Custom.Order;

public class OrderAlreadyPaidException extends RuntimeException{

    public OrderAlreadyPaidException() {
        super("Order is already paid");
    }

}
