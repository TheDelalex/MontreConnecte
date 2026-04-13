package Controleur;

import Modele.Ecran.MontreEcran;

import java.awt.*;

public class MontreControleur implements EcranControleur{
    @Override
    public boolean gere(MontreEcran ecran) {
        return false;
    }

    @Override
    public void dessiner(Graphics2D g2, Shape boitier) {

    }
}
