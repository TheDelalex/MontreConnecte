package ecran;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;
import java.util.Optional;

/**
 * Ecran Batterie
 *
 * Regroupe :
 *  - Le niveau de la batterie
 *  - L'affichage du logo de la batterie
 *  - L'affichage du niveau de la batterie
 */
public class BatterieEcran implements Ecran, RepaintAware {
    private int niveau = 100; // On mets une valeur par défaut mais il faudra la retirer quand on sera sur une implémentation réel
    private Runnable repaint = () -> {};

    /**
     * Constructeur.
     * Dans un cas réel, ce constructeur devra récupérer la batterie de la montre
     */
    public BatterieEcran() {}

    @Override
    public String getTitre() {
        return "BatterieEcran";
    }

    @Override
    public void dessiner(Graphics2D g2, Shape boitier) {
        Rectangle b = boitier.getBounds();
        int cx = b.width  / 2;
        int cy = b.height / 2;
        int zone = Math.min(b.width, b.height);

        dessinerBatterie(g2, cx, cy - zone / 4, zone / 3);
        dessinerNiveauBatterie(g2, cx, cy, zone);
    }

    @Override
    public void setRepaint(Runnable repaint) {
        this.repaint = repaint;
    }

    @Override
    public Optional<JPanel> getPanelInteractif() {
        return Ecran.super.getPanelInteractif();
    }

    @Override
    public void onActivation() {
        Ecran.super.onActivation();
    }

    @Override
    public void onDesactivation() {
        Ecran.super.onDesactivation();
    }

    @Override
    public void onSuppression() {
        Ecran.super.onSuppression();
    }

    /**
     * Méthode qui dessine le logo de la batterie. Elle délégue la partie de ces tâches
     * à d'autre méthode
     * @param g2 contexte graphique
     * @param cx centre x
     * @param topY top y
     * @param size taille
     */
    private void dessinerBatterie(Graphics2D g2, int cx, int topY, int size) {
        g2.setStroke(new BasicStroke(size * 0.04f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        Path2D corps = construireCorps(cx, topY, size);
        Path2D embout = construireEmbout(cx, topY, size);

        // Corps en blanc
        g2.setColor(Color.WHITE);
        g2.fill(corps);
        g2.setColor(Color.BLACK);
        g2.draw(corps);

        // Embout en gris
        g2.setColor(Color.WHITE);
        g2.fill(embout);
        g2.setColor(Color.BLACK);
        g2.draw(embout);
    }

    /**
     * Construis le corps de la batterie, c'est-à-dire le tracé
     * @param cx centre x
     * @param topY top y
     * @param size taille
     * @return Path2D représentant le tracé du corps de la batterie
     */
    private Path2D construireCorps(int cx, int topY, int size) {
        int corpW = (int)(size * 0.55);
        int corpH = (int)(size * 1.0);
        int corpX = cx - corpW / 2;

        Path2D p = new Path2D.Double();
        p.moveTo(corpX, topY);
        p.lineTo(corpX + corpW, topY);
        p.lineTo(corpX + corpW, topY + corpH);
        p.lineTo(corpX, topY + corpH);
        p.closePath();
        return p;
    }

    /**
     * Construis le tracé de l'embout du logo de la batterie
     * @param cx centre x
     * @param topY top y
     * @param size taille
     * @return le tracé de l'embout du logo
     */
    private Path2D construireEmbout(int cx, int topY, int size) {
        int emboutW = (int)(size * 0.22);
        int emboutH = (int)(size * 0.1);
        int emboutX = cx - emboutW / 2;

        Path2D p = new Path2D.Double();
        p.moveTo(emboutX, topY);
        p.lineTo(emboutX, topY - emboutH);
        p.lineTo(emboutX + emboutW, topY - emboutH);
        p.lineTo(emboutX + emboutW, topY);
        p.closePath();
        return p;
    }

    /**
     * Dessine le texte représentant le niveau de la batterie
     * @param g2 contexte graphique
     * @param cx centre x
     * @param cy centre y
     * @param zone zone
     */
    private void dessinerNiveauBatterie(Graphics2D g2, int cx, int cy, int zone) {
        int taille = zone / 5;
        g2.setFont(new Font("SansSerif", Font.BOLD, taille));
        g2.setColor(Color.BLACK);
        String valeur = this.niveau + "%";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(valeur, cx - fm.stringWidth(valeur)/2, cy + zone * 3 / 10);
    }

    public void setNiveau(int n) {
        if (this.niveau <= 0) {
            System.out.println("Batterie à 0%");
        }
        else {
            this.niveau = n;
        }
    }

    public int getNiveau() {
        return this.niveau;
    }
}
