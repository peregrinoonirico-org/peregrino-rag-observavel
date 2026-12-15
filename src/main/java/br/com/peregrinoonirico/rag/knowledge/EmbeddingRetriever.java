package br.com.peregrinoonirico.rag.knowledge;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static net.logstash.logback.argument.StructuredArguments.keyValue;

/**
 * Recuperador com embeddings locais do LangChain4j
 * ({@code all-minilm-l6-v2}, in-process, sem chave de API e sem rede)
 * sobre uma {@link InMemoryEmbeddingStore}.
 *
 * <p>O modelo é treinado predominantemente em inglês, então a ordenação final
 * combina a similaridade do embedding com uma sobreposição simples de
 * palavras-chave em português (busca híbrida). A interface {@link Retriever}
 * permite trocar por um banco vetorial de verdade sem tocar nos serviços.
 */
@Component
public class EmbeddingRetriever implements Retriever {

    private static final Logger log = LoggerFactory.getLogger(EmbeddingRetriever.class);

    private final EmbeddingModel embeddingModel = new AllMiniLmL6V2EmbeddingModel();
    private final InMemoryEmbeddingStore<TextSegment> store = new InMemoryEmbeddingStore<>();

    public EmbeddingRetriever() {
        for (KnowledgeBase.Document doc : KnowledgeBase.documents()) {
            TextSegment segment = TextSegment.from(doc.text());
            segment.metadata().put("document_id", doc.id());
            segment.metadata().put("title", doc.title());
            Embedding embedding = embeddingModel.embed(segment).content();
            store.add(embedding, segment);
        }
        log.info("knowledge_base_indexed",
                keyValue("event", "knowledge_base_indexed"),
                keyValue("documents", KnowledgeBase.documents().size()),
                keyValue("embedding_model", "all-minilm-l6-v2 (local)"));
    }

    @Override
    public List<RetrievedChunk> retrieve(String question, int topK) {
        Embedding queryEmbedding = embeddingModel.embed(question).content();
        EmbeddingSearchResult<TextSegment> result = store.search(
                EmbeddingSearchRequest.builder()
                        .queryEmbedding(queryEmbedding)
                        .maxResults(Math.max(topK * 3, topK))
                        .build());

        Set<String> queryWords = words(question);
        List<RetrievedChunk> ranked = result.matches().stream()
                .map(match -> toChunk(match, queryWords))
                .sorted(Comparator.comparingDouble(RetrievedChunk::score).reversed())
                .limit(topK)
                .toList();

        log.info("retrieval_completed",
                keyValue("event", "retrieval_completed"),
                keyValue("chunks", ranked.size()),
                keyValue("sources", ranked.stream().map(RetrievedChunk::documentId).toList()));
        return ranked;
    }

    private RetrievedChunk toChunk(EmbeddingMatch<TextSegment> match, Set<String> queryWords) {
        TextSegment segment = match.embedded();
        double keywordBoost = keywordOverlap(queryWords, words(segment.text()));
        double score = match.score() + 0.35 * keywordBoost;
        return new RetrievedChunk(
                segment.metadata().getString("document_id"),
                segment.metadata().getString("title"),
                segment.text(),
                score);
    }

    private static double keywordOverlap(Set<String> queryWords, Set<String> docWords) {
        if (queryWords.isEmpty()) {
            return 0.0;
        }
        long hits = queryWords.stream().filter(docWords::contains).count();
        return (double) hits / queryWords.size();
    }

    private static Set<String> words(String text) {
        String normalized = Normalizer.normalize(text.toLowerCase(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return Arrays.stream(normalized.split("[^a-z0-9]+"))
                .filter(w -> w.length() > 3)
                .collect(Collectors.toSet());
    }
}
