package Modele.Montre;

import Modele.Ecran.MontreEcran;
import Modele.Ecran.SettingEcran;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Objects;

public class Montre {
    // Identité de la montre
    private String nom;
    private FormeMontre forme;
    private FondMontre background;

    // Liste des fonctionnalités
    private ArrayList<MontreEcran> liste_ecran;
    private int activeEcranIndex;

    public Montre(String nom, FormeMontre forme, FondMontre background) {
        this.nom = nom;
        this.forme = forme;
        this.background = background;
        this.liste_ecran = new ArrayList<>();
        this.activeEcranIndex = 0;
    }


    /**
     * Ajoute un écran à la montre
     * @param ecran un écran pas ajouté à la montre
     */
    public void addEcran(MontreEcran ecran) {
        if (!liste_ecran.contains(ecran)) {
            liste_ecran.add(ecran);
        }
    }

    /**
     * Supprime un écran de la montre
     * @param ecran un écran ajouté à la montre.
     */
    public void removeEcran(MontreEcran ecran) {
        if (!liste_ecran.contains(ecran)) {
            return;
        }
        if (liste_ecran.size() == 1) {
            return;
        }
        int index = liste_ecran.indexOf(ecran);
        if (Objects.equals(liste_ecran.get(index).getTitle(), "SettingEcran")) {
            return;
        }

        liste_ecran.remove(ecran);

        if (liste_ecran.isEmpty()) {
            activeEcranIndex = 0;
        }
        else if (activeEcranIndex >= liste_ecran.size()) {
            activeEcranIndex = 0;
        }
    }

    /**
     * Renvoie l'écran actif de la montre
     * @return l'objet représentant l'écran actif
     */
    public MontreEcran getActiveEcran() {
        if (liste_ecran.isEmpty()) return null;
        return liste_ecran.get(activeEcranIndex);
    }

    /**
     * Renvoie le nom de l'écran actif
     * @return nom de l'écran actif
     */
    public String getTitleActiveEcran() {
        return this.getActiveEcran().getTitle();
    }

    /**
     * Passe à l'écran suivant sur la montre
     */
    public void nextEcran() {
        if (liste_ecran.size() <= 1) return;
        activeEcranIndex = (activeEcranIndex + 1) % liste_ecran.size();
        System.out.println(getTitleActiveEcran());
    }

    /**
     * Passe à l'écran précédant sur la montre
     */
    public void previousEcran() {
        if (liste_ecran.size() <= 1) return;
        activeEcranIndex = (activeEcranIndex-1+liste_ecran.size()) % liste_ecran.size();
        System.out.println(getTitleActiveEcran());
    }

    public FondMontre getBackground() {
        return background;
    }

    public FormeMontre getForme() {
        return forme;
    }

    public String getNom() {
        return nom;
    }

    public ArrayList<MontreEcran> getListe_ecran() {
        return liste_ecran;
    }
}
