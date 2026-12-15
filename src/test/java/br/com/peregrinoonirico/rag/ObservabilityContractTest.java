package br.com.peregrinoonirico.rag;

import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste de contrato da regra de entrada:
 * nenhum serviço entra sem registro estruturado, métrica e trace_id.
 *
 * Todo serviço novo em /api/** deve ser acrescentado aqui e passar —
 * é assim que a regra é demonstrada e mantida.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ObservabilityContractTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    MeterRegistry meterRegistry;

    @Test
    void askRespondeComFontesTraceIdEMetricas() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/ask")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"Como começo a lembrar dos meus sonhos?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").isNotEmpty())
                .andExpect(jsonPath("$.sources").isArray())
                .andExpect(jsonPath("$.sources[0].documentId").exists())
                .andExpect(jsonPath("$.traceId").exists())
                .andExpect(jsonPath("$.latencyMs").exists())
                .andExpect(jsonPath("$.estimatedCostUsd").exists())
                .andReturn();

        String headerTraceId = result.getResponse().getHeader("X-Trace-Id");
        assertThat(headerTraceId).isNotBlank();
        assertThat(result.getResponse().getContentAsString()).contains(headerTraceId);

        assertThat(meterRegistry.get("peregrino.rag.request.latency")
                .tag("service", "ask").timer().count()).isGreaterThanOrEqualTo(1);
        assertThat(meterRegistry.get("peregrino.rag.response.cost.usd")
                .tag("service", "ask").summary().count()).isGreaterThanOrEqualTo(1);
        assertThat(meterRegistry.get("peregrino.rag.response.tokens")
                .tag("service", "ask").summary().count()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void segundoServicoSegueOMesmoPadrao() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/techniques"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.techniques").isArray())
                .andExpect(jsonPath("$.traceId").exists())
                .andReturn();

        String headerTraceId = result.getResponse().getHeader("X-Trace-Id");
        assertThat(headerTraceId).isNotBlank();
        assertThat(result.getResponse().getContentAsString()).contains(headerTraceId);

        assertThat(meterRegistry.get("peregrino.rag.request.latency")
                .tag("service", "techniques").timer().count()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void erroContaNaMetricaDeErros() throws Exception {
        mockMvc.perform(post("/api/ask")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"\"}"))
                .andExpect(status().isBadRequest());

        assertThat(meterRegistry.get("peregrino.rag.request.errors")
                .tag("service", "ask").counter().count()).isGreaterThanOrEqualTo(1);
    }
}
