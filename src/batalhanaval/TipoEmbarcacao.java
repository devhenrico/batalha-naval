package batalhanaval;

public enum TipoEmbarcacao {
    SUBMARINO("Submarino", 1),
    DESTROIER("Destroier", 2),
    CRUZADOR("Cruzador", 3),
    ENCOURACADO("Encouraçado", 4),
    PORTA_AVIOES("Porta-aviões", 5);

    private final String nome;
    private final int tamanho;

    TipoEmbarcacao(String nome, int tamanho) {
        this.nome = nome;
        this.tamanho = tamanho;
    }

    public String getNome() { return nome; }
    public int getTamanho() { return tamanho; }
}
