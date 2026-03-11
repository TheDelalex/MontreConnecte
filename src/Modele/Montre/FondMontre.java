package Modele.Montre;

import java.awt.Color;

public class FondMontre {
    public enum FondType {
        UNIFORM,
        GRADIENT
    }

    private FondType type;
    private Color couleur_primaire;
    private Color couleur_secondaire;

    public FondMontre(Color couleur_primaire) {
        this.type = FondType.UNIFORM;
        this.couleur_primaire = couleur_primaire;
    }

    public FondMontre(Color couleur_primaire, Color couleur_secondaire) {
        this.type = FondType.GRADIENT;
        this.couleur_primaire = couleur_primaire;
        this.couleur_secondaire = couleur_secondaire;
    }

}
