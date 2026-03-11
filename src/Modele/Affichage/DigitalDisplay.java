package Modele.Affichage;

public class DigitalDisplay implements TempsDisplay {

    public enum TimeFormat {
        H24,            // 14:35
        H24_SECONDS,    // 14:35:22
        H12,            // 02:35 PM
        H12_SECONDS     // 02:35:22 PM
    }

    private TimeFormat format;

    public DigitalDisplay(TimeFormat format) {
        this.format = format;
    }

    public TimeFormat getFormat()       { return format; }
    public void setFormat(TimeFormat f) { this.format = f; }
    public String getDisplayNom() { return "DigitalDisplay"; }
}
