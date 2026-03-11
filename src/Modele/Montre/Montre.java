package Modele.Montre;

import Modele.Ecran.MontreEcran;
import Modele.Affichage.TempsDisplay;

import java.time.LocalTime;
import java.util.ArrayList;

public class Montre {
    // Identité de la montre
    private String nom;
    private FormeMontre forme;
    private FondMontre background;
    private TempsDisplay type_temps;

    // Liste des fonctionnalités
    private ArrayList<MontreEcran> liste_ecran;
    private int activeEcranIndex;

    public Montre(String nom, FormeMontre forme, FondMontre background, TempsDisplay type_temps) {
        this.nom = nom;
        this.forme = forme;
        this.background = background;
        this.type_temps = type_temps;
        this.liste_ecran = new ArrayList<>();
        this.activeEcranIndex = 0;
    }

    public LocalTime getHeureActuel() {
        return LocalTime.now();
    }

    // =====================
    // Gestion des écrans
    // =====================

    public void addEcran(MontreEcran ecran) {
        if (!liste_ecran.contains(ecran)) {
            liste_ecran.add(ecran);
        }
    }

    public void removeEcran(MontreEcran ecran) {
        if (!liste_ecran.contains(ecran)) {
            return;
        }
        int index = liste_ecran.indexOf(ecran);

        liste_ecran.remove(ecran);

        if (liste_ecran.isEmpty()) {
            activeEcranIndex = 0;
        }
        else if (activeEcranIndex >= liste_ecran.size()) {
            activeEcranIndex = 0;
        }
    }

    public MontreEcran getActiveEcran() {
        if (liste_ecran.isEmpty()) return null;
        return liste_ecran.get(activeEcranIndex);
    }

    public void nextEcran() {
        if (liste_ecran.size() <= 1) return;

        activeEcranIndex = (activeEcranIndex + 1) % liste_ecran.size();
    }

    public void previousEcran() {
        if (liste_ecran.size() <= 1) return;

        activeEcranIndex = (activeEcranIndex-1+liste_ecran.size()) % liste_ecran.size();
    }

}
