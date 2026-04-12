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
    public void addEcran(MontreEcran ecran) {
        if (!ecranDisponible.contains(ecran)) {
            ecranDisponible.add(ecran);
        }
    }
}
