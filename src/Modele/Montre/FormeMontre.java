package Modele.Montre;

import java.awt.*;

public class FormeMontre {

    public enum Forme {
        CARRE,
        ROND
    }

    private Forme forme;
    private int taille;
    private Color couleur;

    public FormeMontre(Forme forme, int taille, Color couleur) {
        this.forme = forme;
        this.taille = taille;
        this.couleur = couleur;
    }
}
