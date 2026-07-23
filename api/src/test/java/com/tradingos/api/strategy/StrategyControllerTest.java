package com.tradingos.api.strategy;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.tradingos.common.domain.Instrument;
import com.tradingos.common.domain.StrategySignal;
import com.tradingos.strategyapi.StrategyMetadata;
import com.tradingos.strategyengine.StrategyEvaluationService;
import com.tradingos.strategyengine.StrategyLifecycleException;
import com.tradingos.strategyengine.StrategyRegistry;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(StrategyController.class)
class StrategyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StrategyRegistry registry;

    @MockBean
    private StrategyEvaluationService evaluationService;

    @Test
    void listStrategiesReturnsRegistryContentsWithActiveState() throws Exception {
        when(registry.listAll()).thenReturn(List.of(new StrategyMetadata("s1", "S1", "1.0", "desc")));
        when(registry.isActive("s1")).thenReturn(true);

        mockMvc.perform(get("/strategies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].metadata.id").value("s1"))
                .andExpect(jsonPath("$[0].active").value(true));
    }

    @Test
    void startDelegatesToRegistry() throws Exception {
        mockMvc.perform(post("/strategies/s1/start")).andExpect(status().isOk());

        verify(registry).start("s1");
    }

    @Test
    void startingUnknownStrategyReturns404() throws Exception {
        doThrow(new StrategyLifecycleException("Unknown strategy id: nope")).when(registry).start("nope");

        mockMvc.perform(post("/strategies/nope/start")).andExpect(status().isNotFound());
    }

    @Test
    void evaluateNowReturnsTheGeneratedSignals() throws Exception {
        StrategySignal signal = StrategySignal.hold(
                "s1", Instrument.nseEquity("RELIANCE"), "no setup", Instant.parse("2026-07-22T10:00:00Z"));
        when(evaluationService.evaluateAll()).thenReturn(List.of(signal));

        mockMvc.perform(post("/strategies/evaluate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].strategyId").value("s1"))
                .andExpect(jsonPath("$[0].action").value("HOLD"));
    }
}
