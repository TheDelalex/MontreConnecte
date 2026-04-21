package ecran;

import javax.swing.*;
import java.awt.*;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

/**
 * Écran chronomètre.
 *
 * Regroupe :
 *   - les données (temps accumulé, état running)
 *   - la logique (start / pause / reset)
 *   - l'affichage graphique (dessiner)
 *   - les boutons Swing interactifs (panel interactif)
 *   - le timer de rafraîchissement (géré via onActivation / onDesactivation)
 */
public class ChronoEcran implements Ecran, RepaintAware {

    private static final int REFRESH_MS = 30; //
    private static final Color COULEUR_TEXTE = Color.WHITE;
    private static final Color COULEUR_BTN_START = new Color(80,  140,  80);
    private static final Color COULEUR_BTN_PAUSE = new Color(180, 130,  30);
    private static final Color COULEUR_BTN_RESET = new Color(160,  60,  60);

    // Instant nous permet de stocker le temps actuel et grâce à Duration, on sera capable d'obtenir le temps qui
    // passe à travers le chronomètre
    private boolean running = false;
    private Instant startInstant = null;
    private Duration tempsAccumule = Duration.ZERO;

    private final JPanel panelBoutons;
    private final JButton btnStartPause;
    private final JButton btnReset;
    private Timer timerRefresh;
    private Runnable repaint = () -> {};

    /**
     * Constructeur
     */
    public ChronoEcran() {
        btnStartPause = creerBouton("Start", COULEUR_BTN_START);
        btnReset = creerBouton("Reset", COULEUR_BTN_RESET);

        // On branche les actions ici
        btnStartPause.addActionListener(e -> toggleStartPause());
        btnReset.addActionListener(e -> { reset(); syncBoutonStart(); repaint.run(); });

        panelBoutons = new JPanel(null);
        panelBoutons.setOpaque(false);
        panelBoutons.add(btnStartPause);
        panelBoutons.add(btnReset);
    }

    /**
     * Démarre le chronomètre
     */
    public void start() {
        if (running) return;
        running      = true;
        startInstant = Instant.now();
    }

    /**
     * Mets en pause le chronomètre
     */
    public void pause() {
        if (!running) return;
        running       = false;
        tempsAccumule = tempsAccumule.plus(Duration.between(startInstant, Instant.now()));
    }

    /**
     * Reset le chronomètre
     */
    public void reset() {
        running       = false;
        startInstant  = null;
        tempsAccumule = Duration.ZERO;
    }

    /**
     * MontrePanel injecte son rafraîchissement.
     */
    public void setRepaint(Runnable repaint) { this.repaint = repaint; }

    @Override
    public Optional<JPanel> getPanelInteractif() { return Optional.of(panelBoutons); }

    @Override
    public void onActivation() {
        timerRefresh = new Timer(REFRESH_MS, e -> repaint.run());
        if (running) timerRefresh.start();
    }

    @Override
    public void onSuppression() {
        reset();
        syncBoutonStart();
        if (timerRefresh != null) { timerRefresh.stop(); timerRefresh = null; }
    }

    @Override
    public void onDesactivation() {
        if (timerRefresh != null) {
            timerRefresh.stop(); timerRefresh = null;
        }
    }

    @Override
    public String getTitre() { return "Chronomètre"; }

    @Override
    public void dessiner(Graphics2D g2, Shape boitier) {
        Rectangle b = boitier.getBounds();
        int cx = b.width / 2;
        int cy = b.height / 2;
        int zone = Math.min(b.width, b.height);

        dessinerTemps(g2, cx, cy - zone / 8, zone);
        positionnerBoutons(cx, cy, zone);
    }

    /**
     * Dessine le texte représentant le temps
     * @param g2 le contexte graphique
     * @param cx centre x
     * @param cy centre y
     * @param zone zone d'ecriture
     */
    private void dessinerTemps(Graphics2D g2, int cx, int cy, int zone) {
        String texte = String.format("%02d:%02d.%02d",
                getMinutes(), getSecondes(), getCentisecondes());
        int taille = Math.max(16, zone / 5);

        g2.setFont(new Font("SansSerif", Font.BOLD, taille));
        g2.setColor(COULEUR_TEXTE);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(texte, cx - fm.stringWidth(texte) / 2, cy + fm.getAscent() / 2);
    }

    /**
     * Positionne les boutons start et reset
     * @param cx centre x
     * @param cy centre y
     * @param zone zone d'ecriture
     */
    private void positionnerBoutons(int cx, int cy, int zone) {
        int btnW = Math.max(50, zone / 5);
        int btnH = Math.max(22, zone / 9);
        int esp  = zone / 12;
        int btnY = cy + zone / 6;

        btnStartPause.setBounds(cx - btnW - esp / 2, btnY, btnW, btnH);
        btnReset.setBounds(cx + esp / 2, btnY, btnW, btnH);
    }

    /**
     * Action des boutons start et pause
     */
    private void toggleStartPause() {
        if (running) {
            pause();
            if (timerRefresh != null) timerRefresh.stop();
        } else {
            start();
            if (timerRefresh != null) timerRefresh.start();
        }
        syncBoutonStart();
        repaint.run();
    }

    /**
     * Synchronise le boutons start par rapport à l'état du chronomètre
     */
    private void syncBoutonStart() {
        btnStartPause.setText(running ? "Pause" : "Start");
        btnStartPause.setBackground(running ? COULEUR_BTN_PAUSE : COULEUR_BTN_START);
    }

    /**
     * Crée un bouton
     * @param label texte affiché dans le boutons
     * @param couleur couleur du bouton
     * @return
     */
    private JButton creerBouton(String label, Color couleur) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("SansSerif", Font.BOLD, 11));
        btn.setForeground(Color.WHITE);
        btn.setBackground(couleur);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public long getMinutes() { return getTempsEcoule().toMinutesPart(); }
    public long getSecondes() { return getTempsEcoule().toSecondsPart(); }
    public long getCentisecondes(){ return getTempsEcoule().toMillisPart() / 10; }
    public Duration getTempsEcoule() {
        if (running) return tempsAccumule.plus(Duration.between(startInstant, Instant.now()));
        return tempsAccumule;
    }
}