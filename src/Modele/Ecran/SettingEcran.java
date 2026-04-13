package Modele.Ecran;

import Modele.Montre.Montre;

import java.util.ArrayList;

public class SettingEcran implements MontreEcran {
    private ArrayList<MontreEcran> ecranDisponible;

    public SettingEcran(ArrayList<MontreEcran> liste) {
        ecranDisponible = liste;
    }
    public SettingEcran() {
        ecranDisponible = new ArrayList<>();
    }

    public String getTitle() { return "SettingEcran"; }

    /**
     * Permet d'ajouter un écran au paramètre.
     * Les écrans non ajoutés au paramètre mais ajouté à la montre sont considéré comme obligatoire pour la montre
     * (L'heure par exemple)
     * @param ecran un écran pas ajouté à la montre
     */
    public void addEcran(MontreEcran ecran) {
        if (!ecranDisponible.contains(ecran)) {
            ecranDisponible.add(ecran);
        }
    }
}
