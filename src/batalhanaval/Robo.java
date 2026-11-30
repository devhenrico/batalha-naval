package batalhanaval;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Robo {
    private final int tamanho;
    private final boolean[][] jaAtirou;
    private final List<int[]> acertosPendentes = new ArrayList<>(); 
    private final Random sorteio = new Random();

    public Robo(int tamanho) {
        this.tamanho = tamanho;
        this.jaAtirou = new boolean[tamanho][tamanho];
    }

    public int[] escolher() {
        List<int[]> alvos = new ArrayList<>();
        for (int[] a : acertosPendentes) {
            for (int[] d : new int[][]{{-1,0},{1,0},{0,-1},{0,1}}) {
                int l = a[0] + d[0], c = a[1] + d[1];
                if (l >= 0 && l < tamanho && c >= 0 && c < tamanho && !jaAtirou[l][c]) {
                    alvos.add(new int[]{l,c});
                }
            }
        }
        for (int i = 0; i < acertosPendentes.size(); i++) {
            for (int j = i + 1; j < acertosPendentes.size(); j++) {
                int[] a = acertosPendentes.get(i), b = acertosPendentes.get(j);
                if (a[0] != b[0] && a[1] != b[1]) continue;
                for (int[] z : new int[][]{a,b}) {
                    int l = z[0] + Integer.compare(z[0], z==a ? b[0] : a[0]);
                    int c = z[1] + Integer.compare(z[1], z==a ? b[1] : a[1]);
                    if (l >= 0 && l < tamanho && c >= 0 && c < tamanho && !jaAtirou[l][c]) {
                        for (int peso=0;peso<3;peso++)alvos.add(new int[]{l,c});
                    }
                }
            }
        }
        if (alvos.isEmpty()) {            
            for (int l = 0; l < tamanho; l++) {
                for (int c = 0; c < tamanho; c++) {
                    if (!jaAtirou[l][c]) alvos.add(new int[]{l, c});
                }
            }
        }
        return alvos.get(sorteio.nextInt(alvos.size()));
    }

    public void informar(int linha, int coluna, Resultado r) {
        jaAtirou[linha][coluna] = true;
        if (r.getTipo() == Resultado.Tipo.ACERTO) {
            acertosPendentes.add(new int[]{linha, coluna});
        } else if (r.getTipo() == Resultado.Tipo.AFUNDOU) {
            for (int[] pos : r.getEmbarcacao().getPosicoes()) {
                acertosPendentes.removeIf(a -> a[0] == pos[0] && a[1] == pos[1]);
            }
        }
    }
}
