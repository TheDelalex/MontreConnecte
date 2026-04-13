package Vue.Ecran;

import Vue.EcranPanel;

import javax.swing.*;
import java.awt.*;

public class SettingEcranPanel extends JPanel implements EcranPanel {
    public void SettingEcranPanel() {
        setOpaque(false);
    }

    @Override
    public void dessiner(Graphics2D g2, Shape boitier) {
        return;
    }
}
