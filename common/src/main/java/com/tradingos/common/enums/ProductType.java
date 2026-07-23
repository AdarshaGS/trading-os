package com.tradingos.common.enums;

/**
 * Order product type as understood by the broker. Only CNC (delivery) is supported: this
 * platform does not place intraday (MIS) or derivative (NRML/F&O) orders.
 */
public enum ProductType {
    CNC
}
