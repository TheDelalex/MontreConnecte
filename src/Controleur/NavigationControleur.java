package Controleur;

import Modele.Montre.Montre;

// Classe un peu spéciale car ce n'est pas un écran donc elle n'implémente pas EcranControleur mais elle
// reste une sorte de controleur de controleur, qui va gérer le switch entre les écrans
public class NavigationControleur {
    private final Montre montre;
    private final Runnable repaint;

    public NavigationControleur(Montre montre, Runnable repaint) {
        this.montre = montre;
        this.repaint = repaint;
    }

    public void nextScreen() {
        montre.nextEcran();
        repaint.run();
    }

    public void previousScreen() {
        montre.previousEcran();
        repaint.run();
    }
}
