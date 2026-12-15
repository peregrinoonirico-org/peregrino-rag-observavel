package br.com.peregrinoonirico.rag.observability;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.UUID;

import static net.logstash.logback.argument.StructuredArguments.keyValue;

/**
 * Componente comum que impõe a regra de entrada a TODOS os serviços /api/**:
 *
 * <ol>
 *   <li>gera (ou propaga) um {@code trace_id} por requisição, colocado no MDC
 *       para aparecer em cada linha de log JSON da chamada, do início ao fim,
 *       e devolvido no header {@code X-Trace-Id};</li>
 *   <li>mede a latência e registra a métrica {@code peregrino.rag.request.latency};</li>
 *   <li>conta erros (status &gt;= 400 ou exceção) em {@code peregrino.rag.request.errors};</li>
 *   <li>emite um registro estruturado {@code request_completed} por chamada,
 *       incluindo custo e tokens quando o serviço os informa via atributos
 *       da requisição ({@link #ATTR_COST_USD}, {@link #ATTR_TOKENS}).</li>
 * </ol>
 *
 * Um serviço novo só entra se passar por aqui — e o teste de contrato
 * {@code ObservabilityContractTest} verifica exatamente isso.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ObservabilityFilter extends OncePerRequestFilter {

    public static final String TRACE_ID_HEADER = "X-Trace-Id";
    public static final String MDC_TRACE_ID = "trace_id";
    public static final String MDC_SERVICE = "service";
    public static final String ATTR_COST_USD = "peregrino.costUsd";
    public static final String ATTR_TOKENS = "peregrino.tokens";

    private static final Logger log = LoggerFactory.getLogger(ObservabilityFilter.class);

    private final RequestMetrics metrics;

    public ObservabilityFilter(RequestMetrics metrics) {
        this.metrics = metrics;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Actuator fica fora: health/metrics são infraestrutura, não serviço de negócio.
        return !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String traceId = resolveTraceId(request);
        String service = serviceName(request.getRequestURI());
        MDC.put(MDC_TRACE_ID, traceId);
        MDC.put(MDC_SERVICE, service);
        response.setHeader(TRACE_ID_HEADER, traceId);

        long startNanos = System.nanoTime();
        boolean failed = false;
        try {
            chain.doFilter(request, response);
        } catch (ServletException | IOException | RuntimeException e) {
            failed = true;
            throw e;
        } finally {
            Duration latency = Duration.ofNanos(System.nanoTime() - startNanos);
            int status = response.getStatus();
            boolean error = failed || status >= 400;

            metrics.recordLatency(service, latency);
            if (error) {
                metrics.recordError(service);
            }

            Double costUsd = (Double) request.getAttribute(ATTR_COST_USD);
            Long tokens = (Long) request.getAttribute(ATTR_TOKENS);
            if (costUsd != null) {
                metrics.recordCost(service, costUsd);
            }
            if (tokens != null) {
                metrics.recordTokens(service, tokens);
            }

            log.info("request_completed",
                    keyValue("event", "request_completed"),
                    keyValue("method", request.getMethod()),
                    keyValue("path", request.getRequestURI()),
                    keyValue("status", status),
                    keyValue("error", error),
                    keyValue("latency_ms", latency.toMillis()),
                    keyValue("cost_usd", costUsd),
                    keyValue("tokens", tokens));

            MDC.remove(MDC_TRACE_ID);
            MDC.remove(MDC_SERVICE);
        }
    }

    private String resolveTraceId(HttpServletRequest request) {
        String inbound = request.getHeader(TRACE_ID_HEADER);
        if (inbound != null && !inbound.isBlank()) {
            return inbound.trim();
        }
        return UUID.randomUUID().toString();
    }

    /** /api/ask -> ask ; /api/techniques -> techniques */
    static String serviceName(String uri) {
        String[] parts = uri.split("/");
        return parts.length > 2 ? parts[2] : "unknown";
    }
}
