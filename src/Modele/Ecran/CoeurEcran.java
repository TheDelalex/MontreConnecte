package Modele.Ecran;

public class CoeurEcran implements MontreEcran {
    private static final int BPM_DEFAUT = 80;
    private int bpm;

    public CoeurEcran() {
        this.bpm = BPM_DEFAUT;
    }

    public CoeurEcran(int bpm) {
        if (bpm < 0) throw new IllegalArgumentException("Le BPM doit être positif");
        this.bpm = bpm;
    }

    public int getBpm() {
        return bpm;
    }

    public void setBpm(int bpm) {
        if (bpm < 0) throw new IllegalArgumentException("Le BPM doit être positifi");
        this.bpm = bpm;
    }

    public String getTitle() {
        return "Coeur";
    }
}
