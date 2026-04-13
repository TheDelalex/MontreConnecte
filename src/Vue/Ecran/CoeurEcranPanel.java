package Vue.Ecran;

import Vue.EcranPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

public class CoeurEcranPanel extends JPanel implements EcranPanel {

    // Couleur du coeur
    private static final Color COULEUR_COEUR = new Color(220, 50,  80);
    private static final Color COULEUR_COEUR_ALT = new Color(255, 110, 130);
    private static final Color COULEUR_TEXTE = Color.WHITE;
    private static final Color COULEUR_LABEL = new Color(190, 190, 190);

    private int bpm; // Donnée injectée par le controleur avant chaque appel à dessiner
    public void setBpm(int bpm) { this.bpm = bpm; }

    public CoeurEcranPanel() {
        setOpaque(false); // le fond est géré par MontrePanel
    }

    /**
     * Dessine l'affichage de compteur de bpm
     * @param g2 contexte graphique
     * @param boitier forme géométrique de la montre
     */
    public void dessiner(Graphics2D g2, Shape boitier) {
        Rectangle b    = boitier.getBounds();
        int cx         = b.x + b.width  / 2;
        int cy         = b.y + b.height / 2;
        int zone       = Math.min(b.width, b.height);

        dessinerCoeur(g2, cx, cy - zone / 4, zone / 3);
        dessinerBpm(g2, cx, cy, zone);
    }

    /**
     * Initialisation du dessin du coeur centré en (cx, topY) de hauteur size
     * @param g2 contexte graphique
     * @param cx coordonné horizontal où est centré le cœur
     * @param topY coordonné vertical où est centré le cœur
     * @param size taille du cœur
     */
    private void dessinerCoeur(Graphics2D g2, int cx, int topY, int size) {
        Path2D coeur = construireCoeur(cx, topY, size);

        // Remplissage dégradé haut→bas
        Rectangle2D bb = coeur.getBounds2D();
        g2.setPaint(new GradientPaint(
                (float) bb.getMinX(), (float) bb.getMinY(), COULEUR_COEUR_ALT,
                (float) bb.getMinX(), (float) bb.getMaxY(), COULEUR_COEUR));
        g2.fill(coeur);

        // Contour
        g2.setColor(COULEUR_COEUR.darker());
        g2.setStroke(new BasicStroke(size * 0.05f,
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(coeur);
    }

    // ---------------------------------------------------------------
    // Valeur BPM + label, centrés sous le cœur
    // ---------------------------------------------------------------

    /**
     * Dessine l'affichage du BPM
     * @param g2 contexte graphique
     * @param cx coordonné horizontal où est centé le BPM
     * @param cy coordonné vertical où est centré le BPM
     * @param zone référence de taille pour que les éléments graphiques s'adaptent à la taille de la montre
     */
    private void dessinerBpm(Graphics2D g2, int cx, int cy, int zone) {
        // Valeur numérique
        int taillePolice = zone / 5;
        g2.setFont(new Font("SansSerif", Font.BOLD, taillePolice));
        g2.setColor(COULEUR_TEXTE);
        String valeur = String.valueOf(bpm);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(valeur,
                cx - fm.stringWidth(valeur) / 2,
                cy + zone * 3 / 10);

        // Label "BPM"
        int tailleLabel = zone / 11;
        g2.setFont(new Font("SansSerif", Font.PLAIN, tailleLabel));
        g2.setColor(COULEUR_LABEL);
        String label = "BPM";
        FontMetrics fmLabel = g2.getFontMetrics();
        g2.drawString(label,
                cx - fmLabel.stringWidth(label) / 2,
                cy + zone * 3 / 10 + tailleLabel + 3);
    }


    /**
     * Dessine les contours du cœur
     * @param cx coordonné horizontal où est centré le cœur
     * @param topY coordonné vertical où est centré le cœur
     * @param size taille du cœur
     * @return les contours du cœur
     */
    private Path2D construireCoeur(int cx, int topY, int size) {
        double tipY = (double) topY + (double) size * 0.95;

        Path2D p = new Path2D.Double();
        p.moveTo(cx, (double) topY + (double) size * 0.25);

        // Arc haut gauche
        p.curveTo((double) cx - (double) size * 0.05, topY,
                (double) cx - (double) size * 0.55, topY,
                (double) cx - (double) size * 0.50, (double) topY + (double) size * 0.35);
        // Flanc gauche vers la pointe
        p.curveTo((double) cx - (double) size * 0.45,
                (double) topY + (double) size * 0.65,
                cx,
                tipY - (double) size * 0.15,
                cx,
                tipY);
        // Flanc droit depuis la pointe
        p.curveTo(cx,
                tipY - (double) size * 0.15,
                (double) cx + (double) size * 0.45,
                (double) topY + (double) size * 0.65,
                (double) cx + (double) size * 0.50,
                (double) topY + (double) size * 0.35);
        // Arc haut droit
        p.curveTo((double) cx + (double) size * 0.55,
                topY,
                (double) cx + (double) size * 0.05,
                topY,
                cx,
                (double) topY + (double) size * 0.25);
        p.closePath();
        return p;
    }
}