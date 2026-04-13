package _Main;

import Controleur.ChronoControleur;
import Controleur.CoeurControleur;
import Controleur.EcranControleur;
import Modele.Ecran.*;
import Modele.Montre.*;
import Vue.MainWindow;
import Vue.MontrePanel;

import javax.swing.*;
import java.awt.Color;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Main {
    static void main() {
        SettingEcran setting = new SettingEcran(); // Les paramètres de la montre.
        Montre montre = new Montre(
                "Montre 1",
                new FormeMontre(FormeMontre.Forme.ROND, 15, Color.BLUE),
                new FondMontre(Color.PINK)
        );

        // Ajoute le modèle ici
        MontreEcran heureDigital = new HeureEcran(HeureEcran.TimeFormat.H12, HeureEcran.TypeHeure.DIGITAL);
        ChronoEcran chrono = new ChronoEcran();
        CoeurEcran coeur = new CoeurEcran();

        montre.addEcran(heureDigital);
        montre.addEcran(chrono);
        montre.addEcran(coeur);
        montre.addEcran(setting);

        // Ajoute l'écran au paramètre si il peut être retiré ou ajouter manuellement par l'utilisateur
        setting.addEcran(chrono);
        setting.addEcran(coeur);


        SwingUtilities.invokeLater(() -> {
            List<EcranControleur> controleurs = new ArrayList<>();
            MainWindow fenetre = new MainWindow(montre, controleurs);
            MontrePanel montrePanel = fenetre.getMontrePanel();

            // Ajoute un autre controleur ici
            CoeurControleur coeurCtrl = new CoeurControleur(coeur, montrePanel::repaint);
            ChronoControleur chronoCtrl = new ChronoControleur(chrono, montrePanel::repaint);

            controleurs.add(coeurCtrl);
            controleurs.add(chronoCtrl);

            new Timer(1000, _ ->
            {
                int bpm = 60+(int)(Math.random() * 80);
                System.out.println(bpm);
                coeurCtrl.mettreAJourBpm(bpm);
            }
            ).start();
        });



    }
}
