package com.tradingos.api.order;

import com.tradingos.brokerapi.Broker;
import com.tradingos.common.domain.Instrument;
import com.tradingos.common.domain.Order;
import com.tradingos.common.enums.ProductType;
import com.tradingos.common.value.Price;
import com.tradingos.common.value.Quantity;
import jakarta.validation.Valid;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderController {

    private final Broker broker;
    private final Clock clock;

    public OrderController(Broker broker, Clock clock) {
        this.broker = broker;
        this.clock = clock;
    }

    @GetMapping("/orders")
    public List<Order> getOrders() {
        return broker.getOrders();
    }

    @PostMapping("/papertrade")
    public Order placePaperTrade(@Valid @RequestBody PaperTradeRequest request) {
        Instrument instrument = Instrument.nseEquity(request.symbol());
        Price limitPrice = request.limitPrice() == null ? null : new Price(request.limitPrice());
        Order order = Order.newOrder(
                UUID.randomUUID().toString(),
                instrument,
                request.side(),
                request.orderType(),
                ProductType.CNC,
                Quantity.of(request.quantity()),
                limitPrice,
                clock.instant());
        return broker.placeOrder(order);
    }
}
