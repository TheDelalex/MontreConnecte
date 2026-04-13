package Controleur;

import Modele.Ecran.CoeurEcran;
import Modele.Ecran.MontreEcran;
import Vue.Ecran.CoeurEcranPanel;

import java.awt.*;

public class CoeurControleur implements EcranControleur{

    private final CoeurEcran modele;
    private final CoeurEcranPanel vue;
    private final Runnable repaint;

    public CoeurControleur(CoeurEcran modele, Runnable repaint) {
        this.modele = modele;
        this.vue = new CoeurEcranPanel();
        this.repaint = repaint;
    }

    /**
     * Vérifie que le paramètre ecran est une instance de CoeurEcran
     * @param ecran un écran de la montre
     * @return boolean
     */
    public boolean gere(MontreEcran ecran) {
        return ecran instanceof CoeurEcran;
    }

    public void dessiner(Graphics2D g2, Shape boitier){
        vue.setBpm(modele.getBpm());
        vue.dessiner(g2, boitier);
    }

    public void mettreAJourBpm(int bpm) {
        modele.setBpm(bpm);
        repaint.run();
    }
}
