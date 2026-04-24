package ecran.rendu;

import ecran.HeureEcran.FormatHeure;

import java.awt.*;
import java.time.LocalTime;

/**
 * Affichage analogique de l'heure (aiguilles).
 */
public class RenduAnalogique implements RenduHeure {

    @Override
    public void dessiner(Graphics2D g2, Shape boitier, LocalTime heure, FormatHeure format) {
        Rectangle b = boitier.getBounds();
        int cx = b.width / 2; // Centre x
        int cy = b.height / 2; // Centre y
        int rayon = Math.min(b.width, b.height) / 2 - 10;

        int h = heure.getHour() % 12;
        int m = heure.getMinute();
        int s = heure.getSecond();

        dessinerGraduations(g2, cx, cy, rayon);

        // Aiguille des heures
        // Grosse formule de calcul des angles
        dessinerAiguille(g2, cx, cy, (h * 30 + m / 2.0) - 90, rayon * 0.5, 5, Color.WHITE);
        // Aiguille des minutes
        // Encore des formules
        dessinerAiguille(g2, cx, cy, m * 6.0 - 90, rayon * 0.75, 3, Color.WHITE);
        // Aiguille des secondes (uniquement si le format l'inclut)
        if (format == FormatHeure.H12_SECONDES)
            dessinerAiguille(g2, cx, cy, s * 6.0 - 90, rayon * 0.85, 1, new Color(220, 80, 80));

        // Point central
        g2.setColor(Color.WHITE);
        g2.fillOval(cx - 5, cy - 5, 10, 10);
    }

    private void dessinerGraduations(Graphics2D g2, int cx, int cy, int rayon) {
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(5));
        for (int i = 0; i < 12; i++) {
            double angle = Math.toRadians(i * 30 - 90);
            int x1 = (int)(cx + Math.cos(angle) * rayon);
            int y1 = (int)(cy + Math.sin(angle) * rayon);
            int x2 = (int)(cx + Math.cos(angle) * (rayon - 8));
            int y2 = (int)(cy + Math.sin(angle) * (rayon - 8));
            g2.drawLine(x1, y1, x2, y2);
        }
    }

    private void dessinerAiguille(Graphics2D g2, int cx, int cy,
                                  double angleDeg, double longueur,
                                  float epaisseur, Color couleur) {
        double rad = Math.toRadians(angleDeg);
        int x = (int)(cx + Math.cos(rad) * longueur);
        int y = (int)(cy + Math.sin(rad) * longueur);
        g2.setColor(couleur);
        g2.setStroke(new BasicStroke(epaisseur, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(cx, cy, x, y);
    }
}