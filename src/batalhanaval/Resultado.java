package batalhanaval;

public class Resultado {
    public enum Tipo { AGUA, ACERTO, AFUNDOU, REPETIDO }

    private final Tipo tipo;
    private final Embarcacao embarcacao;

    public Resultado(Tipo tipo, Embarcacao embarcacao) {
        this.tipo = tipo;
        this.embarcacao = embarcacao;
    }

    public Tipo getTipo() { return tipo; }
    public Embarcacao getEmbarcacao() { return embarcacao; }
}
