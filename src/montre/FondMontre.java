package montre;

import java.awt.Color;

/**
 * Décrit l'apparence du fond de la montre.
 * Actuellement : couleur unie.
 * Facilement extensible vers un dégradé ou une image.
 */
public class FondMontre {

    private Color couleur;
    private Color couleur2;
    private boolean gradient;

    public FondMontre(Color couleur) {
        this.couleur = couleur;
        this.gradient = false;
    }

    public void setGradient(Color c1, Color c2) {
        this.couleur = c1;
        this.couleur2 = c2;
        this.gradient = true;
    }

    public void setCouleur(Color c1) {
        this.couleur = c1;
        this.gradient = false;
    }

    public boolean isGradient() { return this.gradient; }
    public Color getCouleur() { return couleur; }
    public Color getCouleur2() { return couleur2; }
    public void setCouleur1(Color couleur) { this.couleur = couleur; }
    public void setCouleur2(Color couleur) { this.couleur2 = couleur; }
}
