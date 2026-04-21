package ecran.rendu;

import ecran.HeureEcran.FormatHeure;

import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Affichage digital de l'heure.
 */
public class RenduDigital implements RenduHeure {

    // Marge horizontale de chaque côté du texte (% de la largeur disponible)
    private static final double MARGE = 0.10;

    @Override
    public void dessiner(Graphics2D g2, Shape boitier, LocalTime heure, FormatHeure format) {
        Rectangle b = boitier.getBounds();
        int cx = b.width / 2;
        int cy = b.height / 2;
        int zone = Math.min(b.width, b.height);

        String texte = heure.format(DateTimeFormatter.ofPattern(format.pattern));

        // Largeur maximale autorisée pour le texte (cercle : corde au centre = diamètre * 0.8)
        int largeurMax = (int)(zone * (1.0 - MARGE * 2));

        // On part d'une taille initiale et on réduit jusqu'à ce que le texte rentre
        int taille = Math.max(12, zone / 4);
        g2.setFont(new Font("SansSerif", Font.BOLD, taille));
        while (taille > 8 && g2.getFontMetrics().stringWidth(texte) > largeurMax) {
            taille--;
            g2.setFont(new Font("SansSerif", Font.BOLD, taille));
        }

        g2.setColor(Color.WHITE);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(texte,
                cx - fm.stringWidth(texte) / 2,
                cy + fm.getAscent() / 2 - fm.getDescent() / 2);
    }
}