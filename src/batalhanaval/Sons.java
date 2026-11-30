package batalhanaval;

import java.io.ByteArrayOutputStream;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

public final class Sons {
    private static final float TAXA = 22050f;
    private static final Random RUIDO = new Random();
    private static final ExecutorService PALCO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "sons");
        t.setDaemon(true);
        return t;
    });
    private static volatile boolean ligado = true;
    private static volatile SourceDataLine tocando;
    private static volatile SourceDataLine tocandoAmbiente;
    private static volatile boolean ambienteIniciado;
    private static volatile long versaoAudio;

    private Sons() { }

    public static boolean isLigado() { return ligado; }
    public static void setLigado(boolean valor) {
        if (ligado == valor) return;
        ligado = valor;
        versaoAudio++; 
        if (!valor) {
            SourceDataLine atual = tocando;
            if (atual != null) {
                try { atual.stop(); atual.flush(); } catch (Exception ignorada) { }
            }
            SourceDataLine ambiente=tocandoAmbiente;
            if(ambiente!=null) {
                try { ambiente.stop(); ambiente.flush(); } catch(Exception ignorada) { }
            }
        }
    }

    public static synchronized void iniciarAmbiente() {
        if(ambienteIniciado) return;
        ambienteIniciado=true;
        Thread audio=new Thread(() -> {
            while(!Thread.currentThread().isInterrupted()) {
                if(!ligado) {
                    try { Thread.sleep(280); } catch(InterruptedException e) { return; }
                    continue;
                }
                SourceDataLine linha=null;
                final long versao=versaoAudio;
                try {
                    byte[] dados=somAmbiente();
                    if(!ligado || versao!=versaoAudio) continue;
                    AudioFormat formato=new AudioFormat(TAXA,16,1,true,false);
                    linha=AudioSystem.getSourceDataLine(formato);
                    linha.open(formato); tocandoAmbiente=linha; linha.start();
                    int pos=0;
                    while(ligado && versao==versaoAudio && pos<dados.length) {
                        int qtd=Math.min(1024,dados.length-pos);
                        qtd-=qtd%2;
                        if(qtd<=0) break;
                        int escrito=linha.write(dados,pos,qtd);
                        if(escrito<=0) break;
                        pos+=escrito;
                    }
                } catch(Exception semAudio) {
                    try { Thread.sleep(4000); } catch(InterruptedException e) { return; }
                } finally {
                    if(linha!=null) {
                        if(tocandoAmbiente==linha) tocandoAmbiente=null;
                        try { linha.stop(); linha.flush(); linha.close(); } catch(Exception ignorada) {}
                    }
                }
            }
        },"trilha-oceano");
        audio.setDaemon(true);
        audio.start();
    }

    public static void lancamento() { tocar(Sons::somLancamento); }

    public static void agua()       { tocar(Sons::somAgua); }
    public static void embarcacao() { tocar(Sons::somEmbarcacao); }
    public static void bomba()      { tocar(Sons::somBomba); }

    public static void dica()    { tocar(() -> juntar(tom(880, 880, 90), tom(0, 0, 40), tom(1175, 1175, 130))); }
    public static void vitoria() { tocar(() -> juntar(tom(392,392,160),tom(523,523,150),tom(659,659,150),tom(784,784,180),tom(1047,1047,450))); }
    public static void derrota() { tocar(() -> juntar(tom(494,460,240),tom(370,346,260),tom(294,262,280),tom(196,145,550))); }

    private static void tocar(Supplier<byte[]> som) {
        if (!ligado) return;
        final long versao=versaoAudio;
        PALCO.execute(() -> {
            if (!ligado || versao!=versaoAudio) return;
            SourceDataLine linha = null;
            try {
                byte[] dados = som.get();
                if (!ligado || versao!=versaoAudio) return;
                AudioFormat formato = new AudioFormat(TAXA, 16, 1, true, false);
                linha = AudioSystem.getSourceDataLine(formato);
                linha.open(formato);
                if (!ligado || versao!=versaoAudio) return;
                tocando=linha;
                linha.start();
                int offset=0;
                while (ligado && versao==versaoAudio && offset<dados.length) {
                    int n=Math.min(2048,dados.length-offset);
                    n-=n%2;
                    if(n<=0) break;
                    int escritos=linha.write(dados,offset,n);
                    if(escritos<=0) break;
                    offset+=escritos;
                }
                if (ligado && versao==versaoAudio) linha.drain();
            } catch (Exception semAudio) {
            } finally {
                if(linha != null) {
                    if(tocando==linha) tocando=null;
                    try { linha.stop(); linha.flush(); linha.close(); } catch (Exception ignorada) { }
                }
            }
        });
    }

    private static byte[] somAmbiente() {
        int duracao=60_000;
        double[] x=vazio(duracao);
        double phaseA=0,phaseB=0,phaseC=0;
        for(int i=0;i<x.length;i++) {
            double t=i/TAXA;
            double entrada=Math.min(1,t/.45);
            double saida=Math.min(1,(duracao/1000.0-t)/.45);
            double amp=Math.max(0,Math.min(entrada,saida));
            phaseA+=2*Math.PI*(71+1.7*Math.sin(t*.41))/TAXA;
            phaseB+=2*Math.PI*(107+2.9*Math.sin(t*.30))/TAXA;
            phaseC+=2*Math.PI*(163+5*Math.sin(t*.19))/TAXA;
            double onda=(Math.sin(phaseA)*.35+Math.sin(phaseB)*.18+Math.sin(phaseC)*.08);
            double dt=t-2.35;
            double sonar=(dt>0 && dt<.72)?Math.sin(2*Math.PI*(780*dt+175*dt*dt))*Math.exp(-dt*5)*.16:0;
            x[i]=(onda*(.48+.20*Math.sin(t*.6))+sonar)*amp;
        }
        return paraBytes(x,.11);
    }

    private static byte[] somLancamento() {
        double[] x=vazio(320);
        somar(x, seno(290,95,270,110),0,.65);
        somar(x, passaBaixa(ruidoBranco(310,75),1150),0,.40);
        return paraBytes(x,.32);
    }


    private static byte[] somAgua() {
        double[] s = vazio(380);
        somar(s, passaAlta(ruidoBranco(380, 55), 1800), 0, 0.55);
        somar(s, seno(160, 260, 780, 45), 15, 0.80);
        somar(s, seno(120, 380, 900, 35), 110, 0.50);
        somar(s, seno(110, 190, 90, 40), 0, 0.50);
        return paraBytes(s, 0.45);
    }

    private static byte[] somEmbarcacao() {
        double[] s = vazio(500);
        somar(s, seno(180, 170, 55, 55), 0, 0.90);
        somar(s, passaBaixa(ruidoBranco(180, 28), 5000), 0, 0.70);
        double[] metal = vazio(500);
        for (double f : new double[]{410, 618, 947, 1385}) {
            somar(metal, seno(500, f, f, 130), 0, 0.5);
        }
        somar(s, metal, 4, 0.45);
        return paraBytes(s, 0.55);
    }

    private static byte[] somBomba() {
        double[] s = vazio(1100);
        somar(s, ruidoBranco(60, 12), 0, 0.70);
        somar(s, passaBaixa(passaBaixa(ruidoBranco(1100, 230), 700), 700), 0, 1.00);
        somar(s, seno(1100, 120, 28, 260), 0, 0.80);
        somar(s, passaBaixa(ruidoBranco(1100, 420), 260), 120, 0.50);
        return paraBytes(s, 0.70);
    }


    private static double[] vazio(int ms) {
        return new double[(int) (TAXA * ms / 1000)];
    }

    private static void somar(double[] alvo, double[] fonte, int inicioMs, double ganho) {
        double pico = 0;
        for (double v : fonte) pico = Math.max(pico, Math.abs(v));
        if (pico == 0) return;
        int deslocamento = (int) (TAXA * inicioMs / 1000);
        for (int i = 0; i < fonte.length && deslocamento + i < alvo.length; i++) {
            alvo[deslocamento + i] += fonte[i] / pico * ganho;
        }
    }

    private static double ataque(int i) {
        return Math.min(1.0, i / (TAXA * 0.002));
    }

    private static double[] ruidoBranco(int ms, double tauMs) {
        double[] x = vazio(ms);
        for (int i = 0; i < x.length; i++) {
            double t = i / TAXA * 1000;
            x[i] = (RUIDO.nextDouble() * 2 - 1) * ataque(i) * Math.exp(-t / tauMs);
        }
        return x;
    }

    private static double[] seno(int ms, double f0, double f1, double tauMs) {
        double[] x = vazio(ms);
        double fase = 0;
        for (int i = 0; i < x.length; i++) {
            double t = i / TAXA * 1000;
            double f = f0 + (f1 - f0) * (i / (double) x.length);
            fase += 2 * Math.PI * f / TAXA;
            x[i] = Math.sin(fase) * ataque(i) * Math.exp(-t / tauMs);
        }
        return x;
    }

    private static double[] passaBaixa(double[] x, double corteHz) {
        double a = 1 - Math.exp(-2 * Math.PI * corteHz / TAXA);
        double[] y = new double[x.length];
        double anterior = 0;
        for (int i = 0; i < x.length; i++) {
            anterior += a * (x[i] - anterior);
            y[i] = anterior;
        }
        return y;
    }

    private static double[] passaAlta(double[] x, double corteHz) {
        double[] grave = passaBaixa(x, corteHz);
        double[] y = new double[x.length];
        for (int i = 0; i < x.length; i++) y[i] = x[i] - grave[i];
        return y;
    }

    private static byte[] paraBytes(double[] x, double pico) {
        double maximo = 0;
        for (double v : x) maximo = Math.max(maximo, Math.abs(v));
        double escala = maximo == 0 ? 0 : pico / maximo;
        int fade = (int) (TAXA * 0.025);
        byte[] b = new byte[x.length * 2];
        for (int i = 0; i < x.length; i++) {
            double v = x[i] * escala;
            int restante = x.length - i;
            if (restante < fade) v *= restante / (double) fade;
            escrever(b, i, v);
        }
        return b;
    }


    private static byte[] tom(double f0, double f1, int ms) {
        int n = (int) (TAXA * ms / 1000);
        byte[] b = new byte[n * 2];
        double fase = 0;
        for (int i = 0; i < n; i++) {
            double t = i / (double) n;
            fase += 2 * Math.PI * (f0 + (f1 - f0) * t) / TAXA;
            double v = Math.sin(fase) * envelope(i, n) * 0.35;
            escrever(b, i, v);
        }
        return b;
    }

    private static double envelope(int i, int n) {
        return ataque(i) * (1.0 - (double) i / n);
    }

    private static void escrever(byte[] b, int i, double v) {
        short s = (short) (Math.max(-1.0, Math.min(1.0, v)) * Short.MAX_VALUE);
        b[2 * i] = (byte) (s & 0xFF);
        b[2 * i + 1] = (byte) ((s >> 8) & 0xFF);
    }

    private static byte[] juntar(byte[]... partes) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (byte[] p : partes) out.write(p, 0, p.length);
        return out.toByteArray();
    }
}
