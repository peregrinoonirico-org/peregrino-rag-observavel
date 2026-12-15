package br.com.peregrinoonirico.rag.answer;

import br.com.peregrinoonirico.rag.knowledge.Retriever.RetrievedChunk;

import java.util.List;

/**
 * Composição da resposta a partir dos trechos recuperados.
 *
 * Hoje a implementação é um compositor extrativo local (stub, sem LLM e sem
 * custo). Para plugar um modelo real, basta uma nova implementação desta
 * interface usando o LangChain4j (ex.: OpenAiChatModel, GoogleAiGeminiChatModel)
 * com {@code billable = true} — observabilidade e cálculo de custo não mudam.
 */
public interface AnswerComposer {

    record ComposedAnswer(String text, String model, boolean billable,
                          long inputTokens, long outputTokens) {
    }

    ComposedAnswer compose(String question, List<RetrievedChunk> chunks);
}
