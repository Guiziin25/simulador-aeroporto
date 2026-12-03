package aeroporto;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Configuração inicial da simulação, lida de um arquivo .properties.
 * Valores ausentes assumem um padrão; valores inválidos geram uma mensagem clara.
 */
public class Configuracao {

    public final int avioesParaPousar;
    public final int avioesParaDecolar;
    public final int pistas;
    public final long tempoOperacaoMs;
    public final long delayAposPousoMs;
    public final long delayAposDecolagemMs;
    public final long intervaloPainelMs;
    public final boolean limparTela;
    /** Duração da simulação em segundos; 0 significa rodar até o usuário encerrar (Ctrl+C). */
    public final int duracaoSimulacaoSegundos;

    private Configuracao(Properties p) {
        this.avioesParaPousar = inteiro(p, "avioesParaPousar", 3, 0);
        this.avioesParaDecolar = inteiro(p, "avioesParaDecolar", 3, 0);
        this.pistas = inteiro(p, "pistas", 2, 1);
        this.tempoOperacaoMs = inteiro(p, "tempoOperacaoMs", 2000, 0);
        this.delayAposPousoMs = inteiro(p, "delayAposPousoMs", 3000, 0);
        this.delayAposDecolagemMs = inteiro(p, "delayAposDecolagemMs", 5000, 0);
        this.intervaloPainelMs = inteiro(p, "intervaloPainelMs", 1000, 100);
        this.duracaoSimulacaoSegundos = inteiro(p, "duracaoSimulacaoSegundos", 0, 0);
        this.limparTela = Boolean.parseBoolean(p.getProperty("limparTela", "true").trim());

        if (avioesParaPousar + avioesParaDecolar < 1) {
            throw new IllegalArgumentException(
                    "Configuração inválida: é preciso ao menos 1 avião (avioesParaPousar + avioesParaDecolar).");
        }
    }

    public static Configuracao carregar(String caminho) throws IOException {
        Properties propriedades = new Properties();
        try (FileInputStream entrada = new FileInputStream(caminho);
             InputStreamReader leitor = new InputStreamReader(entrada, StandardCharsets.UTF_8)) {
            propriedades.load(leitor);
        }
        return new Configuracao(propriedades);
    }

    public int totalAvioes() {
        return avioesParaPousar + avioesParaDecolar;
    }

    private static int inteiro(Properties p, String chave, int padrao, int minimo) {
        String texto = p.getProperty(chave);
        if (texto == null || texto.isBlank()) {
            return padrao;
        }
        int valor;
        try {
            valor = Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Configuração inválida: '" + chave + "' deve ser um número inteiro, mas é '" + texto + "'.");
        }
        if (valor < minimo) {
            throw new IllegalArgumentException(
                    "Configuração inválida: '" + chave + "' deve ser no mínimo " + minimo + ", mas é " + valor + ".");
        }
        return valor;
    }
}
