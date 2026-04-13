package Vue.Ecran;

import Vue.EcranPanel;

import java.awt.*;
import javax.swing.*;

public class HeureEcranPanel extends JPanel implements EcranPanel {
    public HeureEcranPanel() {
        setOpaque(false);
    }

    @Override
    public void dessiner(Graphics2D g2, Shape boitier) {
        return;
    }
}
