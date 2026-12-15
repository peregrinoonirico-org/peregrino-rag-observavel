# Peregrino Onírico — RAG observável 🌙

Esqueleto executável do protótipo RAG sobre o Peregrino Onírico, em
**Java 21 + Spring Boot 3.5 + LangChain4j**, observável desde o primeiro serviço:

- **log JSON estruturado** em cada chamada, do início ao fim;
- **`trace_id` ponta a ponta** — o mesmo identificador em todas as linhas de log
  da requisição, no header `X-Trace-Id` e no corpo da resposta;
- **métricas de latência, erro e custo por resposta** (Micrometer + Actuator).

> **Regra de entrada:** nenhum serviço entra sem registro estruturado, métrica e
> identificador de rastreio. O padrão é imposto por um filtro comum
> (`ObservabilityFilter`, aplicado a todo `/api/**`) e verificado pelo teste de
> contrato `ObservabilityContractTest`. Serviço novo = acrescentar o serviço ao
> teste e passar.

O laboratório é o próprio Peregrino Onírico (técnicas de sonhos lúcidos).
Nenhum dado confidencial de terceiros entra em exemplo, registro ou métrica.

## Como rodar

Pré-requisitos: JDK 21 e Maven 3.9+.

```bash
mvn spring-boot:run
# ou, gerando o jar:
mvn -DskipTests package
java -jar target/peregrino-rag-observavel-0.1.0.jar
```

O serviço sobe em `http://localhost:8080`.

### Pergunta de teste

```bash
curl -s -X POST http://localhost:8080/api/ask \
  -H 'Content-Type: application/json' \
  -d '{"question":"Como começo a lembrar dos meus sonhos?"}'
```

Resposta (resumo): `answer` com fontes citadas, `sources`, `traceId`,
`latencyMs`, `estimatedCostUsd`, `inputTokens`, `outputTokens` — e o mesmo
`traceId` no header `X-Trace-Id`.

### Segundo serviço (mesmo padrão)

```bash
curl -s http://localhost:8080/api/techniques
```

Lista as técnicas da base, com `traceId` no corpo e no header, log JSON e
métrica de latência — igual ao `/api/ask`, porque passa pelo mesmo filtro.

### Saúde e métricas

```bash
curl -s http://localhost:8080/actuator/health
curl -s http://localhost:8080/actuator/metrics/peregrino.rag.request.latency
curl -s http://localhost:8080/actuator/metrics/peregrino.rag.request.errors
curl -s http://localhost:8080/actuator/metrics/peregrino.rag.response.cost.usd
curl -s http://localhost:8080/actuator/metrics/peregrino.rag.response.tokens
```

### Testes

```bash
mvn test
```

O `ObservabilityContractTest` verifica os dois serviços: resposta com fontes,
`X-Trace-Id` igual ao `traceId` do corpo, métricas de latência/custo/tokens
registradas e contador de erros após uma requisição inválida.

## Arquitetura em poucas linhas

```
POST /api/ask ──► ObservabilityFilter (trace_id + MDC + métricas + log JSON)
                      │
                      ├─► EmbeddingRetriever  (LangChain4j, embeddings locais
                      │    all-minilm-l6-v2 + InMemoryEmbeddingStore, busca
                      │    híbrida com palavras-chave em pt-BR)
                      ├─► AnswerComposer      (interface; hoje um compositor
                      │    extrativo local — stub sem LLM e sem custo)
                      └─► CostEstimator       (tokens estimados × tabela de
                           preços configurável)
GET /api/techniques ──► mesmo filtro, mesmo padrão
```

- **Base de conhecimento:** 8 textos curtos escritos para o protótipo
  (diário de sonhos, testes de realidade, sinais de sonho, MILD, WBTB, SSILD,
  estabilização, higiene do sono) em `knowledge/KnowledgeBase.java`.
- **Embeddings locais:** o modelo `all-minilm-l6-v2` roda dentro do processo,
  sem chave de API e sem rede. Como ele é treinado sobretudo em inglês, a
  ordenação combina similaridade do embedding com sobreposição de
  palavras-chave em português.
- **Custo por resposta:** fórmula real (tokens de entrada/saída × preços em
  `peregrino.pricing.*` no `application.yml`). Com o stub extrativo o custo é
  0 porque ele não é faturável — mas campo, log e métrica já existem e são
  calculados pela mesma fórmula que valerá com um LLM real.
- **Logs:** JSON via Logback + encoder Logstash; cada linha carrega
  `trace_id` e `service` (MDC). Eventos: `ask_received`,
  `retrieval_completed`, `answer_composed`, `request_completed` (com
  `status`, `error`, `latency_ms`, `cost_usd`, `tokens`).

## Plugar um LLM real depois

1. Adicione a dependência do provedor no LangChain4j (ex.:
   `langchain4j-open-ai` ou `langchain4j-google-ai-gemini`).
2. Crie uma nova implementação de `AnswerComposer` chamando o modelo com a
   pergunta + trechos recuperados, retornando `billable = true` e os tokens
   reais de uso.
3. Ajuste `peregrino.pricing.*` para os preços do modelo escolhido.
4. Nada muda em filtro, logs ou métricas — o custo passa a ser calculado e
   registrado automaticamente.

## Estender ao multicanal (Q3)

O núcleo (`Retriever` + `AnswerComposer` + observabilidade) não sabe nada de
HTTP: cada canal novo (WhatsApp, Teams, e-mail, chat) entra como um adaptador
fino que chama o mesmo serviço de pergunta/resposta, propagando um
`trace_id` por conversa/mensagem. Como o filtro já aceita um `X-Trace-Id`
recebido, o rastreio atravessa canais sem retrabalho. A regra de entrada vale
para cada canal: log estruturado, métrica e trace_id — ou não entra.

## Próximos passos (ritmo de 4–6 h/semana)

1. **Semana 1:** rodar local, fazer 10 perguntas reais e anotar onde a
   recuperação erra; ajustar textos da base.
2. **Semana 2:** trocar a base em código por arquivos Markdown versionados e
   recarregar na subida; medir latência de indexação no log.
3. **Semana 3:** plugar um LLM real atrás de `AnswerComposer` (com chave em
   variável de ambiente) e conferir custo por resposta nas métricas.
4. **Semana 4:** conjunto de avaliação com 30 perguntas e respostas esperadas;
   registrar acerto das fontes como métrica.
5. **Depois:** banco vetorial persistente, primeiro canal (chat web) e
   painel simples de latência/custo a partir das métricas do Actuator.
