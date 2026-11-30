package batalhanaval;

import java.util.ArrayList;
import java.util.List;

public class Embarcacao {
    private final TipoEmbarcacao tipo;
    private final List<int[]> posicoes = new ArrayList<>();
    private int acertos = 0;
    private boolean vertical;

    public Embarcacao(TipoEmbarcacao tipo) {
        this.tipo = tipo;
    }

    public void adicionarPosicao(int linha, int coluna) {
        posicoes.add(new int[]{linha, coluna});
    }

    public void setVertical(boolean valor) { vertical = valor; }
    public boolean isVertical() { return vertical; }

    public void registrarAcerto() { acertos++; }

    public boolean estaAfundada() { return acertos >= tipo.getTamanho(); }

    public TipoEmbarcacao getTipo() { return tipo; }
    public List<int[]> getPosicoes() { return posicoes; }
}
