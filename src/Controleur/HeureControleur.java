package Controleur;

import Modele.Ecran.MontreEcran;

import java.awt.*;

public class HeureControleur implements EcranControleur {

    /**
     * Vérifie que le paramètre ecran est une instance de HeureEcran
     * @param ecran un écran de la montre
     * @return boolean
     */
    @Override
    public boolean gere(MontreEcran ecran) {
        return false;
    }

    @Override
    public void dessiner(Graphics2D g2, Shape boitier) {

    }
}
