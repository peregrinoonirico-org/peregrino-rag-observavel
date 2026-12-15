package br.com.peregrinoonirico.rag.knowledge;

import java.util.List;

/** Recuperação de trechos relevantes da base de conhecimento. */
public interface Retriever {

    record RetrievedChunk(String documentId, String title, String text, double score) {
    }

    List<RetrievedChunk> retrieve(String question, int topK);
}
