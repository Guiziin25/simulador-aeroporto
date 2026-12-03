package aeroporto;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Avião: entidade concorrente (uma thread) com ciclo de vida infinito.
 *
 * Quem começa no ar: pede pouso, pousa, espera, pede decolagem, decola, volta a pedir pouso...
 * Quem começa no solo: pede decolagem, decola, volta a pedir pouso, pousa...
 * O avião só se comunica com a Torre, nunca com outro avião.
 */
public class Aviao extends Thread {

    private final String codigo;
    private final Torre torre;
    private final Registro registro;
    private final Estatisticas estatisticas;
    private final Configuracao configuracao;

    private boolean noAr; // usada apenas pela própria thread do avião
    private volatile SituacaoAviao situacao; // lida pelo painel
    private final AtomicInteger operacoes = new AtomicInteger();

    public Aviao(String codigo, boolean comecaNoAr, Torre torre, Registro registro,
                 Estatisticas estatisticas, Configuracao configuracao) {
        super("aviao-" + codigo);
        this.codigo = codigo;
        this.noAr = comecaNoAr;
        this.situacao = comecaNoAr ? SituacaoAviao.NO_AR : SituacaoAviao.NO_SOLO;
        this.torre = torre;
        this.registro = registro;
        this.estatisticas = estatisticas;
        this.configuracao = configuracao;
    }

    public String getCodigo() {
        return codigo;
    }

    public SituacaoAviao getSituacao() {
        return situacao;
    }

    /** Quantidade de pousos e decolagens concluídos por este avião. */
    public int getOperacoes() {
        return operacoes.get();
    }

    @Override
    public String toString() {
        return codigo;
    }

    @Override
    public void run() {
        try {
            while (!isInterrupted()) {
                if (noAr) {
                    pousar();
                } else {
                    decolar();
                }
            }
        } catch (InterruptedException e) {
            interrupt();
        } catch (ConflitoDePistaException e) {
            registro.registrar("!!! " + codigo + " encerrado por erro de concorrência: " + e.getMessage());
            throw e;
        }
    }

    private void pousar() throws InterruptedException {
        assert noAr : "Só pode pousar quem está no ar";
        situacao = SituacaoAviao.AGUARDANDO_POUSO;
        registro.registrar(codigo + " pede autorização para POUSAR");
        Pista pista = torre.solicitarPouso(this);
        assert pista.getOcupante() == this : "O avião só pode usar a pista depois de autorizado pela Torre";

        situacao = SituacaoAviao.POUSANDO;
        registro.registrar(codigo + " POUSANDO na pista " + pista.getNumero());
        try {
            Thread.sleep(configuracao.tempoOperacaoMs);
        } finally {
            torre.liberarPista(pista, this); // a pista é liberada mesmo se a thread for interrompida
        }

        noAr = false;
        situacao = SituacaoAviao.NO_SOLO;
        operacoes.incrementAndGet();
        estatisticas.registrarPouso();
        registro.registrar(codigo + " pousou e está no solo");
        Thread.sleep(configuracao.delayAposPousoMs);
    }

    private void decolar() throws InterruptedException {
        assert !noAr : "Só pode decolar quem está no solo";
        situacao = SituacaoAviao.AGUARDANDO_DECOLAGEM;
        registro.registrar(codigo + " pede autorização para DECOLAR");
        Pista pista = torre.solicitarDecolagem(this);
        assert pista.getOcupante() == this : "O avião só pode usar a pista depois de autorizado pela Torre";

        situacao = SituacaoAviao.DECOLANDO;
        registro.registrar(codigo + " DECOLANDO na pista " + pista.getNumero());
        try {
            Thread.sleep(configuracao.tempoOperacaoMs);
        } finally {
            torre.liberarPista(pista, this);
        }

        noAr = true;
        situacao = SituacaoAviao.NO_AR;
        operacoes.incrementAndGet();
        estatisticas.registrarDecolagem();
        registro.registrar(codigo + " decolou e está no ar");
        Thread.sleep(configuracao.delayAposDecolagemMs);
    }
}
