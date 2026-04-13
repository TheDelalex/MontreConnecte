package Modele.Ecran;

import java.time.LocalTime;

public class HeureEcran implements MontreEcran {

    public enum TypeHeure {
        ANALOGIQUE,
        DIGITAL
    }

    public enum TimeFormat {
        H24,            // 14:35
        H24_SECONDS,    // 14:35:22
        H12,            // 02:35 PM
        H12_SECONDS     // 02:35:22 PM
    }

    private final TimeFormat format;
    private TypeHeure type;

    public HeureEcran(TimeFormat format, TypeHeure type) {
        if (type == TypeHeure.ANALOGIQUE) { // Une heure analogique ne peut pas être retranscrit en format 24h
            if (format == TimeFormat.H24_SECONDS) {
                this.format = TimeFormat.H12_SECONDS;
            }
            else if (format == TimeFormat.H24) {
                this.format = TimeFormat.H12;
            }
            else {
                this.format = format;
            }
        }
        else {
            this.format = format;
        }
        this.type = type;
    }

    public String getTitle() {
        return "Heure";
    }

    /**
     * Renvoie l'heure actuel
     * @return l'heure actuel
     */
    public LocalTime getCurrentTime() {
        return LocalTime.now();
    }

}
