package Controleur;

import Modele.Ecran.MontreEcran;

import java.awt.*;

public interface EcranControleur {
    boolean gere(MontreEcran ecran);
    void dessiner(Graphics2D g2, Shape boitier);
}
