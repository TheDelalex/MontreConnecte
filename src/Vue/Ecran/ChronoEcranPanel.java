package Vue.Ecran;

import Vue.EcranPanel;

import java.awt.*;

public class ChronoEcranPanel implements EcranPanel {

    /**
     * Dessine l'affichage du Chronomètre
     * @param g2 contexte graphique
     * @param boitier forme géométrique de la montre
     */
    @Override
    public void dessiner(Graphics2D g2, Shape boitier) {
        Rectangle b    = boitier.getBounds();
        int cx         = b.x + b.width  / 2;
        int cy         = b.y + b.height / 2;
        int zone       = Math.min(b.width, b.height);

        dessinerNom(g2, cx, cy, zone);
    }

    public void dessinerNom(Graphics2D g2, int cx, int cy, int zone) {
        int tailleLabel = zone / 11;
        g2.setFont(new Font("SansSerif", Font.PLAIN, tailleLabel));
        g2.setColor(Color.WHITE);
        String label = "Chrono";
        FontMetrics fmLabel = g2.getFontMetrics();
        g2.drawString(label,
                cx - fmLabel.stringWidth(label) / 2,
                cy + fmLabel.getAscent() / 2);
    }
}
