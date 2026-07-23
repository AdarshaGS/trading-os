package com.tradingos.api.position;

import com.tradingos.brokerapi.Broker;
import com.tradingos.common.domain.Position;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PositionController {

    private final Broker broker;

    public PositionController(Broker broker) {
        this.broker = broker;
    }

    @GetMapping("/positions")
    public List<Position> getPositions() {
        return broker.getPositions();
    }
}
