package batalhanaval;

public enum Nivel {
    FACIL("Fácil", 6, 30, new int[]{4, 2, 1, 1, 1}),
    INTERMEDIARIO("Intermediário", 7, 35, new int[]{4, 3, 1, 1, 1}),
    DIFICIL("Difícil", 8, 40, new int[]{6, 2, 2, 2, 1});

    private final String nome;
    private final int tamanho;
    private final int tiros;
    private final int[] quantidades;

    Nivel(String nome, int tamanho, int tiros, int[] quantidades) {
        this.nome = nome;
        this.tamanho = tamanho;
        this.tiros = tiros;
        this.quantidades = quantidades;
    }

    public String getNome() { return nome; }
    public int getTamanho() { return tamanho; }
    public int getTiros() { return tiros; }

    public int getQuantidade(TipoEmbarcacao tipo) {
        return quantidades[tipo.ordinal()];
    }

    public int getTotalEmbarcacoes() {
        int total = 0;
        for (int q : quantidades) total += q;
        return total;
    }
}
