package br.com.peregrinoonirico.rag.api;

import br.com.peregrinoonirico.rag.answer.AnswerComposer;
import br.com.peregrinoonirico.rag.answer.CostEstimator;
import br.com.peregrinoonirico.rag.knowledge.Retriever;
import br.com.peregrinoonirico.rag.observability.ObservabilityFilter;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

import static net.logstash.logback.argument.StructuredArguments.keyValue;

/**
 * Primeiro serviço: pergunta e resposta com fontes citadas (RAG).
 * Nasce observável: log JSON, trace_id e métricas vêm do filtro comum.
 */
@RestController
public class AskController {

    private static final Logger log = LoggerFactory.getLogger(AskController.class);

    private final Retriever retriever;
    private final AnswerComposer composer;
    private final CostEstimator costEstimator;

    public AskController(Retriever retriever, AnswerComposer composer, CostEstimator costEstimator) {
        this.retriever = retriever;
        this.composer = composer;
        this.costEstimator = costEstimator;
    }

    public record AskRequest(String question) {
    }

    public record Source(String documentId, String title, double score) {
    }

    public record AskResponse(String answer, List<Source> sources, String model,
                              String traceId, long latencyMs, double estimatedCostUsd,
                              long inputTokens, long outputTokens) {
    }

    @PostMapping("/api/ask")
    public ResponseEntity<?> ask(@RequestBody(required = false) AskRequest request,
                                 HttpServletRequest httpRequest) {
        long startNanos = System.nanoTime();
        String traceId = MDC.get(ObservabilityFilter.MDC_TRACE_ID);

        if (request == null || request.question() == null || request.question().isBlank()) {
            log.warn("ask_rejected_empty_question",
                    keyValue("event", "ask_rejected_empty_question"));
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Informe a pergunta no campo 'question'.",
                    "traceId", traceId));
        }

        String question = request.question().trim();
        log.info("ask_received",
                keyValue("event", "ask_received"),
                keyValue("question_chars", question.length()));

        List<Retriever.RetrievedChunk> chunks = retriever.retrieve(question, 3);
        AnswerComposer.ComposedAnswer composed = composer.compose(question, chunks);
        double costUsd = costEstimator.estimateUsd(composed);
        long totalTokens = composed.inputTokens() + composed.outputTokens();

        // Informa custo e tokens ao filtro comum, que registra métrica + log final.
        httpRequest.setAttribute(ObservabilityFilter.ATTR_COST_USD, costUsd);
        httpRequest.setAttribute(ObservabilityFilter.ATTR_TOKENS, totalTokens);

        long latencyMs = (System.nanoTime() - startNanos) / 1_000_000;
        List<Source> sources = chunks.stream()
                .map(c -> new Source(c.documentId(), c.title(), Math.round(c.score() * 1000.0) / 1000.0))
                .toList();

        return ResponseEntity.ok(new AskResponse(
                composed.text(), sources, composed.model(), traceId,
                latencyMs, costUsd, composed.inputTokens(), composed.outputTokens()));
    }
}
