package br.com.peregrinoonirico.rag;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Protótipo RAG observável do Peregrino Onírico.
 *
 * Regra de entrada do projeto: nenhum serviço entra sem registro estruturado
 * (log JSON), métrica (latência, erro, custo) e identificador de rastreio
 * (trace_id) ponta a ponta. O padrão é imposto pelo filtro comum em
 * {@code observability/ObservabilityFilter} e verificado pelo teste de
 * contrato {@code ObservabilityContractTest}.
 */
@SpringBootApplication
public class PeregrinoRagApplication {

    public static void main(String[] args) {
        SpringApplication.run(PeregrinoRagApplication.class, args);
    }
}
