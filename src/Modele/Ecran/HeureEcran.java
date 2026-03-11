package Modele.Ecran;

import java.time.LocalTime;

public class HeureEcran implements MontreEcran {

    private boolean showSecondes;

    public HeureEcran(boolean showSecondes) {
        this.showSecondes = showSecondes;
    }

    public HeureEcran() {
        this.showSecondes = true;
    }

    public String getTitle() {
        return "Heure";
    }

    public LocalTime getCurrentTime() {
        return LocalTime.now();
    }

    public boolean isShowSeconds()          { return showSecondes; }
    public void setShowSeconds(boolean s)   { this.showSecondes = s; }

}
