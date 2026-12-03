package aeroporto;

import java.util.concurrent.atomic.AtomicInteger;

/** Contadores da simulação (thread-safe), atualizados pelos aviões e lidos pelo painel. */
public class Estatisticas {

    private final AtomicInteger pousos = new AtomicInteger();
    private final AtomicInteger decolagens = new AtomicInteger();
    private final long inicioNanos = System.nanoTime();

    public void registrarPouso() {
        pousos.incrementAndGet();
    }

    public void registrarDecolagem() {
        decolagens.incrementAndGet();
    }

    public int getPousos() {
        return pousos.get();
    }

    public int getDecolagens() {
        return decolagens.get();
    }

    public long segundosDecorridos() {
        return (System.nanoTime() - inicioNanos) / 1_000_000_000L;
    }

    public String resumo() {
        long total = segundosDecorridos();
        return String.format("Resumo: %d pousos e %d decolagens em %02d:%02d.",
                getPousos(), getDecolagens(), total / 60, total % 60);
    }
}
