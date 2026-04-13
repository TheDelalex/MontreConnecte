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

    /**
     * Lance le chronomètre
     */
    public void start() {
        if (running) return;
        running = true;
        startInstant = Instant.now();
    }

    /**
     * Mets en pause le chronomètre
     */
    public void pause() {
        if (!running) return;
        temps_accumule = temps_accumule.plus(Duration.between(startInstant, Instant.now()));
    }

    /**
     * Mets le chronomètre à zéro, en supprimant les laps
     */
    public void reset() {
        running = false;
        startInstant = null;
        temps_accumule = Duration.ZERO;
        laps.clear();
    }

    /**
     * Laps le temps actuel : enregistre le temps actuel sans arrêté le chrono
     */
    public void lap() {
        if (!running) return;
        laps.add(getTempsEcoule());
    }

    /**
     * Renvoie le temps écoulé
     * @return le temps écoulé
     */
    public Duration getTempsEcoule() {
        if (running) {
            return temps_accumule.plus(Duration.between(startInstant, Instant.now()));
        }
        return temps_accumule;
    }

    /**
     * Renvoie le temps écoulé en minute
     * @return les minutes écoulé
     */
    public long getMinutes() {
        return getTempsEcoule().toMinutesPart();
    }

    /**
     * Renvoie le temps écoulé en seconde
     * @return les secondes écoulé
     */
    public long getSecondes() {
        return getTempsEcoule().toSecondsPart();
    }

    /**
     * Renvoie le temps écoulé en centiseconde
     * @return les centiseconde écoulé
     */
    public long getCentisecondes() {
        return getTempsEcoule().toMinutesPart() / 10;
    }

    /**
     * Savoir si le chrono est en cours
     * @return vrai si le chrono est en cours, faux sinon
     */
    public boolean isRunning() { return running; }

    // Empêche la modifiation de la liste
    // Je cast parce qu'il veut pas utiliser unmodifiableList avec l'arraylist c'est bizarre
    public ArrayList<Duration> getLaps() { return (ArrayList<Duration>) Collections.unmodifiableList(laps); }
}
