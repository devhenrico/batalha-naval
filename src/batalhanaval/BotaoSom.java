package batalhanaval;

import java.awt.Font;
import javax.swing.JToolTip;

final class BotaoSom extends BotaoEstilizado {
    private static final long serialVersionUID = 1L;
    BotaoSom() {
        super("", Tema.DESTAQUE);
        setFont(Tema.fonte(Font.BOLD,12));
        setHorizontalAlignment(CENTER);
        setMargin(new java.awt.Insets(3, 0, 3, 0));
        atualizar();
        addActionListener(e -> {
            Sons.setLigado(!Sons.isLigado());
            atualizar();
        });
    }
    @Override public JToolTip createToolTip() {
        return new DicaEstilizada(this);
    }
    private void atualizar() {
        boolean ligado=Sons.isLigado();
        setText(ligado?"SOM LIGADO":"SOM MUDO");
        marcarSom(ligado);
        setToolTipText(ligado?"Clique para silenciar os efeitos sonoros":"Clique para ativar os efeitos sonoros");
        getAccessibleContext().setAccessibleDescription(ligado?"Desativar som":"Ativar som");
    }
}
