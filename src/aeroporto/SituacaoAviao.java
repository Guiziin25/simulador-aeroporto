package aeroporto;

/** Situação de um avião em cada momento do seu ciclo de vida (exibida no painel). */
public enum SituacaoAviao {
    NO_AR("No ar"),
    AGUARDANDO_POUSO("Aguardando pouso"),
    POUSANDO("Pousando"),
    NO_SOLO("No solo"),
    AGUARDANDO_DECOLAGEM("Aguardando decolagem"),
    DECOLANDO("Decolando");

    private final String descricao;

    SituacaoAviao(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
