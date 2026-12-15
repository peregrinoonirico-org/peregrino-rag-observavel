package br.com.peregrinoonirico.rag.observability;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.DistributionSummary;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Métricas do protótipo, expostas em {@code /actuator/metrics}.
 *
 * <ul>
 *   <li>{@code peregrino.rag.request.latency} — latência por resposta (Timer, tag {@code service})</li>
 *   <li>{@code peregrino.rag.request.errors} — erros por serviço (Counter, tag {@code service})</li>
 *   <li>{@code peregrino.rag.response.cost.usd} — custo estimado por resposta em USD (DistributionSummary)</li>
 *   <li>{@code peregrino.rag.response.tokens} — tokens estimados por resposta (DistributionSummary)</li>
 * </ul>
 */
@Component
public class RequestMetrics {

    private final MeterRegistry registry;

    public RequestMetrics(MeterRegistry registry) {
        this.registry = registry;
    }

    public void recordLatency(String service, Duration duration) {
        Timer.builder("peregrino.rag.request.latency")
                .description("Latência por resposta")
                .tag("service", service)
                .register(registry)
                .record(duration);
    }

    public void recordError(String service) {
        Counter.builder("peregrino.rag.request.errors")
                .description("Erros por serviço")
                .tag("service", service)
                .register(registry)
                .increment();
    }

    public void recordCost(String service, double costUsd) {
        DistributionSummary.builder("peregrino.rag.response.cost.usd")
                .description("Custo estimado por resposta (USD)")
                .tag("service", service)
                .register(registry)
                .record(costUsd);
    }

    public void recordTokens(String service, long tokens) {
        DistributionSummary.builder("peregrino.rag.response.tokens")
                .description("Tokens estimados por resposta")
                .tag("service", service)
                .register(registry)
                .record(tokens);
    }
}
