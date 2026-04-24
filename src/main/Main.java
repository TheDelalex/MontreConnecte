package main;

import config.ConfigSauvegarde;
import ecran.*;
import ecran.HeureEcran.FormatHeure;
import montre.FondMontre;
import montre.FormeMontre;
import montre.Montre;
import ui.MainWindow;

import javax.swing.*;
import java.awt.*;

public class Main {

    public static void main(String[] args) {

        Montre montre = new Montre(
                "Montre 1",
                new FormeMontre(FormeMontre.Forme.ROND, 16, Color.BLUE),
                new FondMontre(Color.PINK)
        );

        // Les lignes de code suivantes sont inutiles dans un cas réel
        // mais comme ceci est une simulation, on a besoin de stocker l'objet
        // pour changer les valeurs à la main.
        CoeurEcran coeur = new CoeurEcran();
        BatterieEcran batterie = new BatterieEcran();
        batterie.setNiveau(100);

        montre.ajouterEcran(new HeureEcran(FormatHeure.H24, montre));
        montre.ajouterEcran(new ChronoEcran());
        montre.ajouterEcran(coeur);
        montre.ajouterEcran(batterie);
        montre.ajouterEcran(new ParametreEcran(montre));

        SwingUtilities.invokeLater(() -> {
            MainWindow fenetre = new MainWindow(montre);

            // On charge la config APRÈS la création de la fenêtre, puis on
            // demande un rafraîchissement pour synchroniser la visibilité
            // des panels interactifs avec l'état restauré.
            ConfigSauvegarde.charger(montre);
            fenetre.getMontrePanel().rafraichir();

            new Timer(1000, e -> coeur.setBpm(60 + (int)(Math.random() * 80))).start();
            new Timer(1000, e -> batterie.setNiveau(batterie.getNiveau()-1)).start();
        });
    }
}