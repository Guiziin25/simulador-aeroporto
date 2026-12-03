package aeroporto;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Ponto de entrada. Uso: java -ea -cp out aeroporto.Principal config/C1.properties
 *
 * A simulação roda até o usuário apertar Ctrl+C ou até acabar a duração configurada
 * (duracaoSimulacaoSegundos). Em ambos os casos, um resumo é impresso ao final.
 */
public class Principal {

    private static final AtomicBoolean encerrado = new AtomicBoolean(false);

    public static void main(String[] args) throws Exception {
        String caminho = args.length > 0 ? args[0] : "config/C1.properties";
        Configuracao configuracao;
        try {
            configuracao = Configuracao.carregar(caminho);
        } catch (IOException e) {
            System.err.println("Não foi possível ler a configuração '" + caminho + "': " + e.getMessage());
            return;
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            return;
        }

        Registro registro = new Registro(12);
        Estatisticas estatisticas = new Estatisticas();

        List<Pista> pistas = new ArrayList<>();
        for (int i = 1; i <= configuracao.pistas; i++) {
            pistas.add(new Pista(i));
        }

        Torre torre = new Torre(pistas, registro);
        Thread threadTorre = new Thread(torre, "torre");
        threadTorre.setDaemon(true);
        threadTorre.start();

        List<String> codigos = gerarCodigos(configuracao.totalAvioes());
        List<Aviao> avioes = new ArrayList<>();
        for (int i = 0; i < configuracao.totalAvioes(); i++) {
            boolean comecaNoAr = i < configuracao.avioesParaPousar;
            avioes.add(new Aviao(codigos.get(i), comecaNoAr, torre, registro, estatisticas, configuracao));
        }

        Painel painel = new Painel(torre, registro, estatisticas, avioes, configuracao);
        painel.iniciar();

        // Ctrl+C: para o painel e imprime o resumo.
        Runtime.getRuntime().addShutdownHook(new Thread(() -> encerrar(painel, estatisticas)));

        for (Aviao aviao : avioes) {
            aviao.start();
        }

        if (configuracao.duracaoSimulacaoSegundos > 0) {
            Thread.sleep(configuracao.duracaoSimulacaoSegundos * 1000L);
            for (Aviao aviao : avioes) {
                aviao.interrupt();
            }
        }
        for (Aviao aviao : avioes) {
            aviao.join();
        }
        encerrar(painel, estatisticas);
    }

    private static void encerrar(Painel painel, Estatisticas estatisticas) {
        if (encerrado.compareAndSet(false, true)) {
            painel.parar();
            System.out.println();
            System.out.println(estatisticas.resumo());
        }
    }

    /** Códigos de voo de empresas brasileiras: AD = Azul, G3 = Gol, LA = LATAM. */
    private static List<String> gerarCodigos(int quantidade) {
        String[] companhias = {"AD", "G3", "LA"};
        Random sorteio = new Random(2774);
        Set<String> usados = new LinkedHashSet<>();
        while (usados.size() < quantidade) {
            usados.add(companhias[usados.size() % companhias.length] + " " + (1000 + sorteio.nextInt(9000)));
        }
        return new ArrayList<>(usados);
    }
}
