package ecran;

/**
 * Interface optionnelle pour les écrans qui ont besoin d'un rafraîchissement
 * (typiquement les écrans avec un timer interne).
 * MontrePanel détecte cette interface et injecte son propre repaint,
 * sans avoir à connaître les types concrets des écrans.
 */
public interface RepaintAware {
    void setRepaint(Runnable repaint);
}
