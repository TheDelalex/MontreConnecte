package Modele.Montre;

import java.awt.Color;

public class FondMontre {

    private Color couleur_primaire;

    // Constructeur pour montre à couleur uniforme
    public FondMontre(Color couleur_primaire) {
        this.couleur_primaire = couleur_primaire;
    }

    public Color getColor() {
        return this.couleur_primaire;
    }



}
