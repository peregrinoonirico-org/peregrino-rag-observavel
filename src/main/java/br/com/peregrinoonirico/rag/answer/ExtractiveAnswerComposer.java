package br.com.peregrinoonirico.rag.answer;

import br.com.peregrinoonirico.rag.knowledge.Retriever.RetrievedChunk;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

import static net.logstash.logback.argument.StructuredArguments.keyValue;

/**
 * Compositor extrativo local (STUB substituível).
 *
 * Monta a resposta citando os trechos recuperados, sem chamar nenhum LLM:
 * roda offline, não precisa de chave de API e tem custo zero. Os tokens são
 * estimados do mesmo jeito que seriam com um modelo real, para a métrica de
 * custo já nascer exercitada.
 */
@Component
public class ExtractiveAnswerComposer implements AnswerComposer {

    private static final Logger log = LoggerFactory.getLogger(ExtractiveAnswerComposer.class);

    @Override
    public ComposedAnswer compose(String question, List<RetrievedChunk> chunks) {
        String context = chunks.stream()
                .map(RetrievedChunk::text)
                .collect(Collectors.joining("\n"));

        String answer;
        if (chunks.isEmpty()) {
            answer = "Ainda não tenho material sobre isso na base do Peregrino Onírico. "
                    + "Tente perguntar sobre diário de sonhos, testes de realidade, MILD, WBTB ou SSILD.";
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("Com base no material do Peregrino Onírico:\n\n");
            for (RetrievedChunk chunk : chunks) {
                sb.append("• ").append(chunk.title()).append(": ")
                        .append(firstSentences(chunk.text(), 2)).append("\n\n");
            }
            sb.append("Fontes: ").append(chunks.stream()
                    .map(RetrievedChunk::title)
                    .collect(Collectors.joining(", "))).append(".");
            answer = sb.toString().trim();
        }

        long inputTokens = estimateTokens(question + "\n" + context);
        long outputTokens = estimateTokens(answer);

        log.info("answer_composed",
                keyValue("event", "answer_composed"),
                keyValue("model", "extractive-stub"),
                keyValue("input_tokens", inputTokens),
                keyValue("output_tokens", outputTokens));

        return new ComposedAnswer(answer, "extractive-stub", false, inputTokens, outputTokens);
    }

    /** Estimativa simples e documentada: ~4 caracteres por token. */
    static long estimateTokens(String text) {
        return Math.max(1, Math.round(text.length() / 4.0));
    }

    private static String firstSentences(String text, int count) {
        String[] sentences = text.split("(?<=\\.)\\s+");
        int n = Math.min(count, sentences.length);
        return String.join(" ", java.util.Arrays.copyOf(sentences, n));
    }
}
