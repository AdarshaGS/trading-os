package com.tradingos.brokerapi;

public class OrderNotFoundException extends BrokerException {

    public OrderNotFoundException(String clientOrderId) {
        super("No order found with clientOrderId " + clientOrderId);
    }
}
