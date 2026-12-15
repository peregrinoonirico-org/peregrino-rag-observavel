package br.com.peregrinoonirico.rag.answer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Custo estimado por resposta: tokens estimados × tabela de preços
 * configurável ({@code peregrino.pricing.*} no application.yml).
 *
 * Com o compositor extrativo local (não faturável), o custo é 0 — mas o campo
 * e a métrica já existem e são calculados pela mesma fórmula que valerá com
 * um LLM real.
 */
@Component
public class CostEstimator {

    private final double inputUsdPer1kTokens;
    private final double outputUsdPer1kTokens;

    public CostEstimator(
            @Value("${peregrino.pricing.input-usd-per-1k-tokens}") double inputUsdPer1kTokens,
            @Value("${peregrino.pricing.output-usd-per-1k-tokens}") double outputUsdPer1kTokens) {
        this.inputUsdPer1kTokens = inputUsdPer1kTokens;
        this.outputUsdPer1kTokens = outputUsdPer1kTokens;
    }

    public double estimateUsd(AnswerComposer.ComposedAnswer answer) {
        if (!answer.billable()) {
            return 0.0;
        }
        return (answer.inputTokens() / 1000.0) * inputUsdPer1kTokens
                + (answer.outputTokens() / 1000.0) * outputUsdPer1kTokens;
    }
}
