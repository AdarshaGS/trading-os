package com.tradingos.brokerapi;

/** Thrown for invalid broker adapter usage (unknown order id, calling placeOrder with a non-NEW order). */
public class BrokerException extends RuntimeException {

    public BrokerException(String message) {
        super(message);
    }
}
