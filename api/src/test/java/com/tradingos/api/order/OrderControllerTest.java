package com.tradingos.api.order;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.tradingos.brokerapi.Broker;
import com.tradingos.common.domain.Instrument;
import com.tradingos.common.domain.Order;
import com.tradingos.common.enums.OrderSide;
import com.tradingos.common.enums.OrderType;
import com.tradingos.common.enums.ProductType;
import com.tradingos.common.value.Quantity;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    private static final Instant NOW = Instant.parse("2026-07-21T10:00:00Z");
    private static final Instrument RELIANCE = Instrument.nseEquity("RELIANCE");

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private Broker broker;

    @MockBean
    private Clock clock;

    @BeforeEach
    void setUp() {
        when(clock.instant()).thenReturn(NOW);
    }

    @Test
    void getOrdersReturnsBrokerOrders() throws Exception {
        Order order = Order.newOrder(
                "c1", RELIANCE, OrderSide.BUY, OrderType.MARKET, ProductType.CNC, Quantity.of(5), null, NOW);
        when(broker.getOrders()).thenReturn(List.of(order));

        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].clientOrderId").value("c1"));
    }

    @Test
    void postPaperTradePlacesAMarketOrder() throws Exception {
        Order acknowledged = Order.newOrder(
                        "ignored", RELIANCE, OrderSide.BUY, OrderType.MARKET, ProductType.CNC, Quantity.of(10), null, NOW)
                .acknowledgedBy("PAPER-1", NOW);
        when(broker.placeOrder(any(Order.class))).thenReturn(acknowledged);

        String body = "{\"symbol\":\"RELIANCE\",\"side\":\"BUY\",\"orderType\":\"MARKET\",\"quantity\":10}";

        mockMvc.perform(post("/papertrade").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.brokerOrderId").value("PAPER-1"));
    }

    @Test
    void postPaperTradeRejectsZeroQuantity() throws Exception {
        String body = "{\"symbol\":\"RELIANCE\",\"side\":\"BUY\",\"orderType\":\"MARKET\",\"quantity\":0}";

        mockMvc.perform(post("/papertrade").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }
}
