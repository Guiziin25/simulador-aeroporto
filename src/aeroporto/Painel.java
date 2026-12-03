package aeroporto;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Painel de controle: desenha no terminal, a cada intervalo configurado, o tempo decorrido,
 * os totais, o estado das pistas, as filas, a situação de cada avião e as últimas mensagens.
 */
public class Painel {

    private final Torre torre;
    private final Registro registro;
    private final Estatisticas estatisticas;
    private final List<Aviao> avioes;
    private final long intervaloMs;
    private final boolean limparTela;
    private ScheduledExecutorService agendador;

    public Painel(Torre torre, Registro registro, Estatisticas estatisticas,
                  List<Aviao> avioes, Configuracao configuracao) {
        this.torre = torre;
        this.registro = registro;
        this.estatisticas = estatisticas;
        this.avioes = avioes;
        this.intervaloMs = configuracao.intervaloPainelMs;
        this.limparTela = configuracao.limparTela;
    }

    public void iniciar() {
        agendador = Executors.newSingleThreadScheduledExecutor(tarefa -> {
            Thread thread = new Thread(tarefa, "painel");
            thread.setDaemon(true);
            return thread;
        });
        agendador.scheduleAtFixedRate(this::desenhar, 0, intervaloMs, TimeUnit.MILLISECONDS);
    }

    public void parar() {
        if (agendador != null) {
            agendador.shutdownNow();
        }
    }

    private void desenhar() {
        try {
            EstadoTorre estado = torre.obterEstado();
            long segundos = estatisticas.segundosDecorridos();
            StringBuilder tela = new StringBuilder();
            if (limparTela) {
                tela.append("\033[H\033[2J");
            }
            tela.append("=========== AEROPORTO - PAINEL DE CONTROLE ===========\n");
            tela.append(String.format("Tempo: %02d:%02d   Pousos: %d   Decolagens: %d%n%n",
                    segundos / 60, segundos % 60, estatisticas.getPousos(), estatisticas.getDecolagens()));

            tela.append("PISTAS\n");
            for (String linha : estado.pistas()) {
                tela.append("  ").append(linha).append('\n');
            }

            tela.append("\nFILA DE POUSO     : ").append(formatar(estado.filaPouso())).append('\n');
            tela.append("FILA DE DECOLAGEM : ").append(formatar(estado.filaDecolagem())).append("\n\n");

            tela.append("AVIÕES\n");
            for (Aviao aviao : avioes) {
                tela.append(String.format("  %-9s %-22s operações: %d%n",
                        aviao.getCodigo(), aviao.getSituacao().getDescricao(), aviao.getOperacoes()));
            }

            tela.append("\nÚLTIMAS MENSAGENS\n");
            for (String mensagem : registro.ultimas()) {
                tela.append("  ").append(mensagem).append('\n');
            }
            System.out.print(tela);
            System.out.flush();
        } catch (RuntimeException e) {
            // Uma falha ao desenhar não deve cancelar o agendamento.
            System.err.println("Falha no painel: " + e);
        }
    }

    private String formatar(List<String> fila) {
        return fila.isEmpty() ? "(vazia)" : String.join(" -> ", fila);
    }
}
