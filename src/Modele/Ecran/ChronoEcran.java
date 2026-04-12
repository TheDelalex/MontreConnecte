package Modele.Ecran;

import java.time.Duration; // Utile pour effectuer des calculs entre deux Instant
import java.time.Instant; // Utile pour capturer l'instant présent
import java.util.ArrayList;
import java.util.Collections;

public class ChronoEcran implements MontreEcran {
    private boolean running;
    private Instant startInstant;
    private Duration temps_accumule;
    private ArrayList<Duration> laps;

    public ChronoEcran() {
        this.running = false;
        this.temps_accumule = Duration.ZERO;
        this.laps = new ArrayList<>();
    }


    public String getTitle() { return "Chronomètre"; }

    public void start() {
        if (running) return;
        running = true;
        startInstant = Instant.now();
    }

    public void pause() {
        if (!running) return;
        temps_accumule = temps_accumule.plus(Duration.between(startInstant, Instant.now()));
    }

    public void reset() {
        running = false;
        startInstant = null;
        temps_accumule = Duration.ZERO;
        laps.clear();
    }

    public void lap() {
        if (!running) return;
        laps.add(getTempsEcoule());
    }

    public Duration getTempsEcoule() {
        if (running) {
            return temps_accumule.plus(Duration.between(startInstant, Instant.now()));
        }
        return temps_accumule;
    }

    public long getMinutes() {
        return getTempsEcoule().toMinutesPart();
    }

    public long getSecondes() {
        return getTempsEcoule().toSecondsPart();
    }

    public long getCentisecondes() {
        return getTempsEcoule().toMinutesPart() / 10;
    }

    public boolean isRunning() { return running; }

    // Empêche la modifiation de la liste
    // Je cast parce qu'il veut pas utiliser unmodifiableList avec l'arraylist c'est bizarre
    public ArrayList<Duration> getLaps() { return (ArrayList<Duration>) Collections.unmodifiableList(laps); }
}
