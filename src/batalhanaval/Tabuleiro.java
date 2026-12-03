package batalhanaval;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class Tabuleiro {
    public static final int MAX_DICAS = 3;

    private final Nivel nivel;
    private final int tamanho;
    private final Embarcacao[][] celulas;
    private final boolean[][] atingida;
    private final boolean[][] revelada;
    private final List<Embarcacao> frota = new ArrayList<>();
    private final Random sorteio = new Random();
    private final boolean tirosIlimitados;
    private int tirosRestantes;
    private int partesAtingidas = 0;
    private int dicasRestantes = MAX_DICAS;

    public Tabuleiro(Nivel nivel) {
        this(nivel, null, false);
    }

    public Tabuleiro(Nivel nivel, List<Embarcacao> frotaManual) {
        this(nivel, frotaManual, false);
    }

    public Tabuleiro(Nivel nivel, boolean tirosIlimitados) {
        this(nivel, null, tirosIlimitados);
    }

    public Tabuleiro(Nivel nivel, List<Embarcacao> frotaManual, boolean tirosIlimitados) {
        this.nivel = nivel;
        this.tamanho = nivel.getTamanho();
        this.celulas = new Embarcacao[tamanho][tamanho];
        this.atingida = new boolean[tamanho][tamanho];
        this.revelada = new boolean[tamanho][tamanho];
        this.tirosIlimitados = tirosIlimitados;
        this.tirosRestantes = tirosIlimitados ? Integer.MAX_VALUE : nivel.getTiros();
        if (frotaManual != null && !frotaManual.isEmpty()) {
            if (!carregarFrota(frotaManual)) {
                throw new IllegalArgumentException("Frota manual inválida para o nível " + nivel.getNome());
            }
        } else {
            while (!posicionarFrota()) {
                frota.clear();
                for (Embarcacao[] linha : celulas) Arrays.fill(linha, null);
            }
        }
    }



    private boolean carregarFrota(List<Embarcacao> origem) {
        int[] contagens = new int[TipoEmbarcacao.values().length];
        for (Embarcacao[] linha : celulas) Arrays.fill(linha, null);
        frota.clear();
        for (Embarcacao modelo : origem) {
            if (modelo.getPosicoes().size() != modelo.getTipo().getTamanho()) return false;
            int[] inicio = modelo.getPosicoes().get(0);
            for (int k=0; k<modelo.getPosicoes().size(); k++) {
                int[] pos = modelo.getPosicoes().get(k);
                if (pos[0] != inicio[0] + (modelo.isVertical()?k:0) ||
                        pos[1] != inicio[1] + (modelo.isVertical()?0:k)) return false;
            }
            Embarcacao copia = new Embarcacao(modelo.getTipo());
            copia.setVertical(modelo.isVertical());
            for (int[] pos : modelo.getPosicoes()) {
                int l = pos[0], c = pos[1];
                if (l < 0 || l >= tamanho || c < 0 || c >= tamanho || celulas[l][c] != null) return false;
                celulas[l][c] = copia;
                copia.adicionarPosicao(l, c);
            }
            contagens[copia.getTipo().ordinal()]++;
            frota.add(copia);
        }
        for (TipoEmbarcacao tipo : TipoEmbarcacao.values()) {
            if (contagens[tipo.ordinal()] != nivel.getQuantidade(tipo)) return false;
        }
        return true;
    }

    public static List<Embarcacao> copiarFrota(List<Embarcacao> origem) {
        List<Embarcacao> copia = new ArrayList<Embarcacao>();
        for (Embarcacao modelo : origem) {
            Embarcacao e = new Embarcacao(modelo.getTipo());
            e.setVertical(modelo.isVertical());
            for (int[] pos : modelo.getPosicoes()) e.adicionarPosicao(pos[0], pos[1]);
            copia.add(e);
        }
        return copia;
    }

    private boolean posicionarFrota() {
        TipoEmbarcacao[] tipos = TipoEmbarcacao.values();
        for (int i = tipos.length - 1; i >= 0; i--) {
            for (int k = 0; k < nivel.getQuantidade(tipos[i]); k++) {
                if (!posicionar(tipos[i])) return false;
            }
        }
        return true;
    }

    private boolean posicionar(TipoEmbarcacao tipo) {
        int t = tipo.getTamanho();
        for (int tentativa = 0; tentativa < 800; tentativa++) {
            boolean vertical = t > 1 && sorteio.nextBoolean();
            int linha = sorteio.nextInt(tamanho - (vertical ? t : 1) + 1);
            int coluna = sorteio.nextInt(tamanho - (vertical ? 1 : t) + 1);
            if (cabe(linha, coluna, t, vertical)) {
                Embarcacao e = new Embarcacao(tipo);
                e.setVertical(vertical);
                for (int i = 0; i < t; i++) {
                    int l = linha + (vertical ? i : 0);
                    int c = coluna + (vertical ? 0 : i);
                    celulas[l][c] = e;
                    e.adicionarPosicao(l, c);
                }
                frota.add(e);
                return true;
            }
        }
        return false;
    }

    private boolean cabe(int linha, int coluna, int t, boolean vertical) {
        for (int i = 0; i < t; i++) {
            int l = linha + (vertical ? i : 0), c = coluna + (vertical ? 0 : i);
            if (celulas[l][c] != null) return false;
        }
        return true;
    }

    public Resultado atirar(int linha, int coluna) {
        if ((!tirosIlimitados && tirosRestantes <= 0) || isVitoria() || atingida[linha][coluna]) {
            return new Resultado(Resultado.Tipo.REPETIDO, null);
        }
        atingida[linha][coluna] = true;
        if (!tirosIlimitados) tirosRestantes--;

        Embarcacao e = celulas[linha][coluna];
        if (e == null) {
            return new Resultado(Resultado.Tipo.AGUA, null);
        }
        partesAtingidas++;
        e.registrarAcerto();
        return new Resultado(e.estaAfundada() ? Resultado.Tipo.AFUNDOU : Resultado.Tipo.ACERTO, e);
    }

    public int[] revelarDica() {
        if (dicasRestantes <= 0) return null;
        List<int[]> candidatas = new ArrayList<>();
        for (Embarcacao e : frota) {
            for (int[] pos : e.getPosicoes()) {
                if (!atingida[pos[0]][pos[1]] && !revelada[pos[0]][pos[1]]) candidatas.add(pos);
            }
        }
        if (candidatas.isEmpty()) return null;
        int[] escolhida = candidatas.get(sorteio.nextInt(candidatas.size()));
        revelada[escolhida[0]][escolhida[1]] = true;
        dicasRestantes--;
        return escolhida;
    }

    public boolean isVitoria() {
        for (Embarcacao e : frota) {
            if (!e.estaAfundada()) return false;
        }
        return true;
    }

    public boolean isDerrota() {
        return !tirosIlimitados && tirosRestantes <= 0 && !isVitoria();
    }

    public int contarAfundadas(TipoEmbarcacao tipo) {
        int n = 0;
        for (Embarcacao e : frota) {
            if (e.getTipo() == tipo && e.estaAfundada()) n++;
        }
        return n;
    }

    public int getTotalPartes() {
        int n = 0;
        for (Embarcacao e : frota) n += e.getTipo().getTamanho();
        return n;
    }

    public boolean foiAtingida(int linha, int coluna) { return atingida[linha][coluna]; }
    public List<Embarcacao> getFrota() { return frota; }
    public int getTirosRestantes() { return tirosRestantes; }
    public int getPartesAtingidas() { return partesAtingidas; }
    public int getDicasRestantes() { return dicasRestantes; }
    public Nivel getNivel() { return nivel; }
}
