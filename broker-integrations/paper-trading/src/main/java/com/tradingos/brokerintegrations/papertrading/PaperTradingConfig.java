package com.tradingos.brokerintegrations.papertrading;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(PaperTradingProperties.class)
public class PaperTradingConfig {
}
