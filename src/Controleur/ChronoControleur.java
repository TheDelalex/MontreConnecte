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

    public boolean gere(MontreEcran ecran) {
        return ecran instanceof ChronoEcran;
    }

    public void dessiner(Graphics2D g2, Shape boitier){
        vue.dessiner(g2, boitier);
    }

}
