package batalhanaval;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class Recordes {
    private static final Path ARQUIVO = Paths.get(System.getProperty("user.home"), ".batalhanaval_recordes.txt");
    private static final Map<String, long[]> DADOS = new TreeMap<>(); 

    static {
        carregar();
    }

    private Recordes() { }

    private static String chaveRobo(Nivel nivel) {
        return "ROBO_" + nivel.name();
    }

    public static long[] get(Nivel nivel) {
        return DADOS.get(nivel.name());
    }

    public static long[] getContraRobo(Nivel nivel) {
        return DADOS.get(chaveRobo(nivel));
    }

    public static boolean registrar(Nivel nivel, int pontos, long tempoMs) {
        return registrar(nivel.name(), pontos, tempoMs);
    }

    public static boolean registrarContraRobo(Nivel nivel, int pontos, long tempoMs) {
        return registrar(chaveRobo(nivel), pontos, tempoMs);
    }

    private static boolean registrar(String chave, int pontos, long tempoMs) {
        long[] atual = DADOS.get(chave);
        boolean melhor = atual == null
                || pontos > atual[0]
                || (pontos == atual[0] && tempoMs < atual[1]);
        if (melhor) {
            DADOS.put(chave, new long[]{pontos, tempoMs});
            salvar();
        }
        return melhor;
    }

    private static boolean chaveValida(String chave) {
        String nome = chave.startsWith("ROBO_") ? chave.substring(5) : chave;
        try {
            Nivel.valueOf(nome);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static void carregar() {
        try {
            if (!Files.exists(ARQUIVO)) return;
            for (String linha : Files.readAllLines(ARQUIVO, StandardCharsets.UTF_8)) {
                String[] p = linha.trim().split(";");
                if (p.length != 3 || !chaveValida(p[0])) continue;
                try {
                    DADOS.put(p[0], new long[]{Long.parseLong(p[1]), Long.parseLong(p[2])});
                } catch (NumberFormatException ignorada) {
                }
            }
        } catch (IOException | RuntimeException ignorada) {
        }
    }

    private static void salvar() {
        List<String> linhas = new ArrayList<>();
        for (Map.Entry<String, long[]> e : DADOS.entrySet()) {
            linhas.add(e.getKey() + ";" + e.getValue()[0] + ";" + e.getValue()[1]);
        }
        try {
            Files.write(ARQUIVO, linhas, StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException ignorada) {
        }
    }
}
