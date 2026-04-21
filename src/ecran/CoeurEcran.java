package ecran;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;


public class CoeurEcran implements Ecran, RepaintAware {

    private static final Color COULEUR_COEUR = new Color(220,  50,  80);
    private static final Color COULEUR_COEUR_ALT = new Color(255, 110, 130);
    private static final Color COULEUR_TEXTE = Color.WHITE;
    private static final Color COULEUR_LABEL = new Color(190, 190, 190);
    private static final int BPM_DEFAUT = 80;

    private int bpm = BPM_DEFAUT;
    private Runnable repaint = () -> {};

    public CoeurEcran() {}

    @Override
    public void setRepaint(Runnable repaint) { this.repaint = repaint; }

    public void setBpm(int bpm) {
        if (bpm < 0) throw new IllegalArgumentException("BPM doit être positif");
        this.bpm = bpm;
        repaint.run();
    }

    @Override
    public String getTitre() { return "Cœur"; }

    @Override
    public void dessiner(Graphics2D g2, Shape boitier) {
        Rectangle b = boitier.getBounds();
        int cx      = b.width  / 2;
        int cy      = b.height / 2;
        int zone    = Math.min(b.width, b.height);

        dessinerCoeur(g2, cx, cy - zone / 4, zone / 3);
        dessinerBpm  (g2, cx, cy, zone);
    }

    /**
     * Dessine un coeur. Appelle la fonction construireCoeur() qui s'occupe de dessiner les contours du coeur
     * @param g2 le contexte graphique
     * @param cx centre x
     * @param topY haut y
     * @param size taille
     */
    private void dessinerCoeur(Graphics2D g2, int cx, int topY, int size) {
        Path2D coeur = construireCoeur(cx, topY, size); // On dessine le contour / le chemin formant le coeur

        Rectangle2D bb = coeur.getBounds2D();
        g2.setPaint(new GradientPaint(
                (float) bb.getMinX(), (float) bb.getMinY(), COULEUR_COEUR_ALT,
                (float) bb.getMinX(), (float) bb.getMaxY(), COULEUR_COEUR));
        g2.fill(coeur);

        g2.setColor(COULEUR_COEUR.darker());
        g2.setStroke(new BasicStroke(size * 0.05f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(coeur);
    }

    /**
     * Dessine le bpm
     * @param g2 le contexte graphique
     * @param cx centre x
     * @param cy centre y
     * @param zone zone d'écriture
     */
    private void dessinerBpm(Graphics2D g2, int cx, int cy, int zone) {
        int taille = zone / 5;
        g2.setFont(new Font("SansSerif", Font.BOLD, taille));
        g2.setColor(COULEUR_TEXTE);
        String valeur = String.valueOf(bpm);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(valeur,
                cx - fm.stringWidth(valeur) / 2,
                cy + zone * 3 / 10);

        int tailleLabel = zone / 11;
        g2.setFont(new Font("SansSerif", Font.PLAIN, tailleLabel));
        g2.setColor(COULEUR_LABEL);
        String label = "BPM";
        FontMetrics fmL = g2.getFontMetrics();
        g2.drawString(label,
                cx - fmL.stringWidth(label) / 2,
                cy + zone * 3 / 10 + tailleLabel + 3);
    }

    /**
     * Construit le "chemin" formant un coeur, c'est-à-dire, le contour du coeur. Utile pour ensuite le remplir
     * de la couleur que l'on veut
     * @param cx centre x
     * @param topY haut y
     * @param size taille
     * @return Path2D formant un coeur vide
     */
    private Path2D construireCoeur(int cx, int topY, int size) {
        double tipY = topY + size * 0.95;
        Path2D p = new Path2D.Double();
        p.moveTo(cx, topY + size * 0.25);
        p.curveTo(cx - size * 0.05, topY,
                cx - size * 0.55, topY,
                cx - size * 0.50, topY + size * 0.35);
        p.curveTo(cx - size * 0.45, topY + size * 0.65,
                cx, tipY - size * 0.15,
                cx, tipY);
        p.curveTo(cx, tipY - size * 0.15,
                cx + size * 0.45, topY + size * 0.65,
                cx + size * 0.50, topY + size * 0.35);
        p.curveTo(cx + size * 0.55, topY,
                cx + size * 0.05, topY,
                cx, topY + size * 0.25);
        p.closePath();
        return p;
    }
}