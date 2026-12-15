package br.com.peregrinoonirico.rag.knowledge;

import java.util.List;

/**
 * Base de conhecimento de laboratório do Peregrino Onírico.
 *
 * Textos curtos escritos para este protótipo (técnicas clássicas de sonhos
 * lúcidos, em linguagem própria). Nenhum dado confidencial de terceiros —
 * o laboratório é o próprio projeto Peregrino Onírico.
 */
public final class KnowledgeBase {

    public record Document(String id, String title, String text) {
    }

    private KnowledgeBase() {
    }

    public static List<Document> documents() {
        return List.of(
                new Document("diario-de-sonhos", "Diário de sonhos",
                        "O diário de sonhos é a base de tudo: quem não lembra dos sonhos não tem onde "
                                + "ficar lúcido. Ao acordar, antes de pegar o celular, anote palavras-chave "
                                + "do que sonhou num caderno ao lado da cama — cenário, pessoas, emoções. "
                                + "Mesmo fragmentos curtos treinam a memória onírica, e em poucos dias os "
                                + "relatos ficam mais longos e nítidos. Anotar no meio da noite, ao acordar "
                                + "de um sonho, e voltar a dormir com a intenção de lembrar mais, aumenta "
                                + "muito a lembrança. Releia o diário toda semana para perceber temas e "
                                + "sinais que se repetem."),
                new Document("testes-de-realidade", "Testes de realidade",
                        "Testes de realidade são checagens simples feitas acordado, várias vezes ao dia, "
                                + "para criar o hábito de questionar se você está sonhando. Exemplos: olhar "
                                + "para as próprias mãos e contar os dedos, tentar ler um texto duas vezes "
                                + "seguidas, apertar o nariz e tentar respirar por ele. Nos sonhos, esses "
                                + "testes costumam falhar de um jeito estranho — dedos a mais, texto que muda, "
                                + "ar que passa pelo nariz tampado — e essa estranheza pode despertar a "
                                + "lucidez. O segredo é fazer o teste com atenção de verdade, perguntando "
                                + "\"estou sonhando?\", e não no piloto automático."),
                new Document("sinais-de-sonho", "Sinais de sonho",
                        "Sinais de sonho são elementos que aparecem com frequência nos seus sonhos e "
                                + "raramente na vida acordada: um lugar conhecido mas alterado, pessoas que "
                                + "já se foram, voar, aparelhos que não funcionam, relógios sem sentido. "
                                + "Identificar os próprios sinais relendo o diário de sonhos permite combinar "
                                + "consigo mesmo: \"da próxima vez que eu vir isso, vou perceber que estou "
                                + "sonhando\". Essa intenção, repetida antes de dormir, funciona como um "
                                + "alarme interno durante o sonho."),
                new Document("mild", "MILD — indução mnemônica",
                        "A técnica MILD usa a memória prospectiva: ao deitar, repita mentalmente uma "
                                + "frase de intenção, como \"da próxima vez que eu estiver sonhando, vou "
                                + "perceber que estou sonhando\", visualizando-se dentro de um sonho recente "
                                + "reconhecendo um sinal de sonho e ficando lúcido. Funciona melhor depois de "
                                + "acordar de um sonho no meio da noite: anote o sonho, imagine-se de volta "
                                + "nele percebendo o sinal, e durma mantendo a intenção. É uma das técnicas "
                                + "mais acessíveis para iniciantes porque não exige acordar de propósito."),
                new Document("wbtb", "WBTB — acordar e voltar a dormir",
                        "No WBTB, você dorme algumas horas, acorda por um período curto — de alguns "
                                + "minutos a meia hora — e volta a dormir com a intenção de sonhar lúcido. "
                                + "A segunda metade da noite concentra os períodos mais longos de sono REM, "
                                + "quando os sonhos são mais vívidos, então voltar a dormir nesse momento "
                                + "aumenta as chances de lucidez. Durante a pausa, ler sobre sonhos lúcidos "
                                + "ou reler o diário ajuda a manter a mente no tema. Combine com o MILD ao "
                                + "voltar para a cama."),
                new Document("ssild", "SSILD — ciclos de sentidos",
                        "O SSILD é um exercício de atenção feito ao voltar a dormir depois de acordar "
                                + "no meio da noite. Em ciclos lentos, você concentra a atenção primeiro na "
                                + "visão (o escuro atrás das pálpebras), depois na audição (os sons do quarto) "
                                + "e depois nas sensações do corpo, repetindo o ciclo algumas vezes sem forçar "
                                + "o sono. A ideia é deixar a mente alerta e relaxada ao mesmo tempo, estado "
                                + "que favorece sonhos vívidos e lúcidos na sequência. Muita gente relata "
                                + "resultados já nas primeiras tentativas."),
                new Document("estabilizacao", "Estabilização do sonho lúcido",
                        "Ao ficar lúcido, a empolgação costuma acordar o sonhador em segundos. Para "
                                + "estabilizar o sonho, envolva os sentidos: esfregue as mãos uma na outra, "
                                + "toque objetos e paredes, gire o corpo do sonho, olhe para detalhes do chão. "
                                + "Dizer em voz alta \"clareza agora\" também ajuda muita gente. Se a cena "
                                + "começar a apagar, concentre-se numa textura próxima até a imagem voltar. "
                                + "Com prática, os sonhos lúcidos duram minutos em vez de segundos."),
                new Document("higiene-do-sono", "Higiene do sono",
                        "Sonhos lúcidos nascem de noites bem dormidas. Horários regulares para dormir e "
                                + "acordar, quarto escuro e fresco, telas longe da cama na última hora e "
                                + "cafeína só até o meio da tarde melhoram a qualidade do sono e a lembrança "
                                + "dos sonhos. Dormir pouco encurta o sono REM do fim da noite, justamente o "
                                + "período mais rico em sonhos. Antes de técnicas avançadas, proteja o sono: "
                                + "é o alicerce de toda a prática do Peregrino Onírico."));
    }
}
