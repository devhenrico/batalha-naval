package batalhanaval;

public class Pontuacao {
    public static final int PONTOS_ACERTO = 10;
    public static final int PENALIDADE_AGUA = 2;
    public static final int BONUS_POR_CASA_AFUNDADA = 5;   
    public static final int BONUS_SEQUENCIA = 2;           
    public static final int BONUS_SEQUENCIA_MAXIMO = 10;
    public static final int BONUS_TIRO_RESTANTE = 10;      
    public static final int BONUS_VITORIA_DUELO = 100;     
    public static final int BONUS_PARTE_INTACTA = 5;       
    public static final int CUSTO_DICA = 15;

    private int pontos = 0;
    private int sequencia = 0;

    public int registrar(Resultado r) {
        switch (r.getTipo()) {
            case AGUA: {
                sequencia = 0;
                int perda = Math.min(pontos, PENALIDADE_AGUA); 
                pontos -= perda;
                return -perda;
            }
            case ACERTO:
            case AFUNDOU: {
                sequencia++;
                int ganho = PONTOS_ACERTO + Math.min((sequencia - 1) * BONUS_SEQUENCIA, BONUS_SEQUENCIA_MAXIMO);
                if (r.getTipo() == Resultado.Tipo.AFUNDOU) {
                    ganho += r.getEmbarcacao().getTipo().getTamanho() * BONUS_POR_CASA_AFUNDADA;
                }
                pontos += ganho;
                return ganho;
            }
            default:
                return 0;
        }
    }

    public int bonusVitoria(int tirosRestantes) {
        int bonus = tirosRestantes * BONUS_TIRO_RESTANTE;
        pontos += bonus;
        return bonus;
    }

    public int bonusDuelo(int partesIntactas) {
        int bonus = BONUS_VITORIA_DUELO + partesIntactas * BONUS_PARTE_INTACTA;
        pontos += bonus;
        return bonus;
    }

    public boolean gastarDica() {
        if (pontos < CUSTO_DICA) return false;
        pontos -= CUSTO_DICA;
        return true;
    }

    public int getPontos() { return pontos; }
    public int getSequencia() { return sequencia; }
}
