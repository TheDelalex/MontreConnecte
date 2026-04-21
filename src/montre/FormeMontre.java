package montre;

import java.awt.Color;

/**
 * Décrit la forme physique du boîtier de la montre.
 * Les propriétés sont maintenant mutables pour permettre
 * leur modification depuis l'écran paramètres.
 */
public class FormeMontre {

    public enum Forme { ROND, CARRE }

    private Forme forme;
    private int taille;
    private Color couleur;

    public FormeMontre(Forme forme, int taille, Color couleur) {
        this.forme = forme;
        this.taille = taille;
        this.couleur = couleur;
    }

    public Forme getForme() { return forme; }
    public int getTaille()  { return taille; }
    public Color getCouleur() { return couleur; }

    public void setForme (Forme forme) { this.forme   = forme; }
    public void setCouleur(Color couleur) { this.couleur = couleur; }
}