package Controleur;

import Modele.Ecran.ChronoEcran;
import Modele.Ecran.MontreEcran;
import Vue.Ecran.ChronoEcranPanel;

import java.awt.*;

public class ChronoControleur implements EcranControleur {
    private final ChronoEcran modele;
    private final ChronoEcranPanel vue;
    private final Runnable repaint;

    public ChronoControleur(ChronoEcran modele, Runnable repaint) {
        this.modele = modele;
        this.vue = new ChronoEcranPanel();
        this.repaint = repaint;
    }

    /**
     * Vérifie que le paramètre ecran est une instance de ChronoEcran
     * @param ecran un écran de la montre
     * @return boolean
     */
    public boolean gere(MontreEcran ecran) {
        return ecran instanceof ChronoEcran;
    }

    /**
     * Crée l'affichage du chronomètre
     * @param g2 Contexte graphique
     * @param boitier la forme de la montre
     */
    public void dessiner(Graphics2D g2, Shape boitier){
        vue.dessiner(g2, boitier);
    }

}
