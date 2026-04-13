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
    static void main() throws InterruptedException {
        SettingEcran setting = new SettingEcran(); // Les paramètres de la montre.
        Montre montre = new Montre(
                "Montre 1",
                new FormeMontre(FormeMontre.Forme.ROND, 15, Color.BLUE),
                new FondMontre(Color.PINK),
                setting
        );

        MontreEcran heureDigital = new HeureEcran(HeureEcran.TimeFormat.H12, HeureEcran.TypeHeure.DIGITAL);
        MontreEcran chrono = new ChronoEcran();
        MontreEcran coeur = new CoeurEcran();

        montre.addEcran(heureDigital);
        montre.addEcran(chrono);
        montre.addEcran(coeur);

        SwingUtilities.invokeLater(() -> {
            List<EcranControleur> controleurs = new ArrayList<>();
            MainWindow fenetre = new MainWindow(montre, controleurs);
            MontrePanel montrePanel = fenetre.getMontrePanel();

            CoeurControleur coeurCtrl = new CoeurControleur((CoeurEcran) coeur, montrePanel::repaint);
            controleurs.add(coeurCtrl);

            ChronoControleur chronoCtrl = new ChronoControleur((ChronoEcran) chrono, montrePanel::repaint);
            controleurs.add(chronoCtrl);

            new Timer(1000, e ->
            {
                int bpm = 60+(int)(Math.random() * 80);
                System.out.println(bpm);
                coeurCtrl.mettreAJourBpm(bpm);
            }
            ).start();
        });



    }
}
