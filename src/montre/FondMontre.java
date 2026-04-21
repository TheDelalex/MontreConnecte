package montre;

import java.awt.Color;

/**
 * Décrit l'apparence du fond de la montre.
 * Actuellement : couleur unie.
 * Facilement extensible vers un dégradé ou une image.
 */
public class FondMontre {

    private Color couleur;

    public FondMontre(Color couleur) {
        this.couleur = couleur;
    }

    public Color getCouleur() { return couleur; }
    public void setCouleur(Color couleur) { this.couleur = couleur; }
}
