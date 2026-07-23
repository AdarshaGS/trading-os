package com.tradingos.api.portfolio;

import com.tradingos.common.domain.Portfolio;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PortfolioController {

    private final PortfolioSnapshotService portfolioSnapshotService;

    public PortfolioController(PortfolioSnapshotService portfolioSnapshotService) {
        this.portfolioSnapshotService = portfolioSnapshotService;
    }

    @GetMapping("/portfolio")
    public Portfolio getPortfolio() {
        return portfolioSnapshotService.snapshot();
    }
}
