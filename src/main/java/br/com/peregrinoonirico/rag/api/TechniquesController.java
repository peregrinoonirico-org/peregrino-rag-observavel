package br.com.peregrinoonirico.rag.api;

import br.com.peregrinoonirico.rag.knowledge.KnowledgeBase;
import br.com.peregrinoonirico.rag.observability.ObservabilityFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static net.logstash.logback.argument.StructuredArguments.keyValue;

/**
 * Segundo serviço de exemplo: lista as técnicas da base.
 *
 * Ele demonstra a regra de entrada: só foi aceito porque passa pelo mesmo
 * filtro comum de observabilidade (log JSON + métrica + trace_id) e pelo
 * teste de contrato {@code ObservabilityContractTest}, igual ao /api/ask.
 */
@RestController
public class TechniquesController {

    private static final Logger log = LoggerFactory.getLogger(TechniquesController.class);

    public record Technique(String id, String title, String summary) {
    }

    public record TechniquesResponse(List<Technique> techniques, String traceId) {
    }

    @GetMapping("/api/techniques")
    public TechniquesResponse techniques() {
        List<Technique> techniques = KnowledgeBase.documents().stream()
                .map(doc -> new Technique(doc.id(), doc.title(), firstSentence(doc.text())))
                .toList();
        log.info("techniques_listed",
                keyValue("event", "techniques_listed"),
                keyValue("count", techniques.size()));
        return new TechniquesResponse(techniques, MDC.get(ObservabilityFilter.MDC_TRACE_ID));
    }

    private static String firstSentence(String text) {
        int end = text.indexOf(". ");
        return end > 0 ? text.substring(0, end + 1) : text;
    }
}
