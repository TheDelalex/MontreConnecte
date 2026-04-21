package ecran;

import ecran.rendu.RenduAnalogique;
import ecran.rendu.RenduDigital;
import ecran.rendu.RenduHeure;
import montre.Montre;

import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;
import java.util.Optional;

/**
 * Écran d'affichage de l'heure.
 *
 * Digital par défaut, bouton de bascule vers l'analogique.
 * Le format (H24, H12, avec/sans secondes) est sélectionnable
 * directement sur l'écran via des petits boutons, en mode
 * digital ET analogique.
 */
public class HeureEcran implements Ecran, RepaintAware {

    public enum FormatHeure {
        H24 ("HH:mm", "24h"),
        H24_SECONDES("HH:mm:ss", "24h+s"),
        H12 ("hh:mm a", "12h"),
        H12_SECONDES("hh:mm:ss a", "12h+s");

        public final String pattern;
        public final String label;
        FormatHeure(String pattern, String label) {
            this.pattern = pattern;
            this.label = label;
        }
    }

    private static final int REFRESH_MS = 100;
    private static final int BTN_BASCULE_W = 110;
    private static final int BTN_BASCULE_H = 22;
    private static final int BTN_FMT_W = 50;
    private static final int BTN_FMT_H = 18;
    private static final int BTN_MARGIN = 50;

    private static final Color COULEUR_BTN_ACTIF = new Color(255, 140, 0);
    private static final Color COULEUR_BTN_INACTIF = new Color(40, 40, 40, 200);

    private RenduHeure renduCourant;
    private final RenduHeure renduDigital = new RenduDigital();
    private final RenduHeure renduAnalogique = new RenduAnalogique();

    private FormatHeure format;
    // Format sauvegardé pour le mode digital — restauré quand on rebascule depuis l'analogique.
    private FormatHeure formatDigital;

    private Montre montre;

    private Runnable repaint = () -> {};
    private Timer timer = null;

    private final JPanel panel;
    private final JButton btnBasculer;
    // Boutons de sélection du format, un par valeur de FormatHeure.
    private final JButton[] btnsFormat = new JButton[FormatHeure.values().length];

    /**
     * Constructeur
     * @param format le format par défaut de la montre
     */
    public HeureEcran(FormatHeure format, Montre montre) {
        this.format = format;
        this.formatDigital = format;
        this.renduCourant = renduDigital;
        this.montre = montre;

        btnBasculer = creerBouton("⟳ Analogique", new Color(40, 40, 40, 210));
        btnBasculer.addActionListener(e -> basculerRendu());

        // Crée les différents boutons pour le changement de format
        FormatHeure[] formats = FormatHeure.values();
        for (int i = 0; i < formats.length; i++) {
            FormatHeure fmt = formats[i];
            btnsFormat[i] = creerBouton(fmt.label, COULEUR_BTN_INACTIF);
            btnsFormat[i].addActionListener(e -> setFormat(fmt));
        }

        panel = new JPanel(null);
        panel.setOpaque(false);

        JPanel panelFormats = new JPanel(new GridLayout(0,2,4,4));
        panelFormats.setOpaque(false);
        for (JButton b : btnsFormat) panelFormats.add(b);

        panel.add(btnBasculer);
        panel.add(panelFormats);

        syncBoutonsFormat();
    }


    /**
     * Change le format d'affichage.
     * En mode analogique, les formats H24 sont automatiquement
     * corrigés en H12 (une horloge analogique ne fait pas de 24h).
     * @param format format vers lequel sera la montre
     */
    public void setFormat(FormatHeure format) {
        this.formatDigital = format;
        if (renduCourant == renduAnalogique) {
            if (format == FormatHeure.H24)          format = FormatHeure.H12;
            if (format == FormatHeure.H24_SECONDES) format = FormatHeure.H12_SECONDES;
        }
        this.format = format;
        syncBoutonsFormat(); // On synchronise les boutons
        repaint.run();
    }

    public FormatHeure getFormat() { return format; }

    /**
     * Bascule le rendu de l'heure entre digital ou analogique
     */
    private void basculerRendu() {
        if (renduCourant == renduDigital) {
            renduCourant = renduAnalogique;
            btnBasculer.setText("⟳ Digital");
            formatDigital = format;
            if (format == FormatHeure.H24) format = FormatHeure.H12;
            if (format == FormatHeure.H24_SECONDES) format = FormatHeure.H12_SECONDES;
        } else {
            renduCourant = renduDigital;
            btnBasculer.setText("⟳ Analogique");
            format = formatDigital;
        }
        syncBoutonsFormat();
        repaint.run();
    }


    @Override public Optional<JPanel> getPanelInteractif() { return Optional.of(panel); }
    @Override public void setRepaint(Runnable repaint) { this.repaint = repaint; }

    @Override
    public void onActivation() {
        timer = new Timer(REFRESH_MS, e -> repaint.run());
        timer.start();
    }

    @Override
    public void onDesactivation() {
        if (timer != null) { timer.stop(); timer = null; }
    }

    @Override public String getTitre() { return "Heure"; }

    @Override
    public void dessiner(Graphics2D g2, Shape boitier) {
        renduCourant.dessiner(g2, boitier, LocalTime.now(), format);
        positionnerBoutons(boitier);
    }


    /**
     * Positionne les boutons en fonction de la forme de la montre
     * @param boitier la montre
     */
    private void positionnerBoutons(Shape boitier) {
        Rectangle b     = boitier.getBounds();
        int panelW      = b.width;
        int panelH      = b.height;
        int basculerX   = (panelW - BTN_BASCULE_W) / 2;
        int basculerY   = panelH - BTN_BASCULE_H - BTN_MARGIN;
        btnBasculer.setBounds(basculerX, basculerY, BTN_BASCULE_W, BTN_BASCULE_H);

        int btnW = 0;
        int btnH = 0;
        for (JButton btn : btnsFormat) {
            Dimension pref = btn.getPreferredSize();
            btnW = Math.max(btnW, pref.width);
            btnH = Math.max(btnH, pref.height);
        }

        btnW += 10;
        int espacement = 4;
        int grilleW = btnW * 2 + espacement;
        int grilleH = btnH * 2 + espacement;
        int grilleX = (panelW - grilleW) / 2;
        int grilleY = basculerY - grilleH - 6;
        panel.getComponent(1).setBounds(grilleX, grilleY, grilleW, grilleH);
    }

    /**
     * Synchronise les boutons avec le format et le rendu actuel de la montre
     */
    private void syncBoutonsFormat() {
        FormatHeure[] formats = FormatHeure.values();
        for (int i = 0; i < formats.length; i++) {
            boolean actif = formats[i] == formatDigital;
            btnsFormat[i].setBackground(actif ? COULEUR_BTN_ACTIF : COULEUR_BTN_INACTIF);
        }
    }

    /**
     * Crée un boutons
     * @param label le texte dans le bouton
     * @param fond la couleur de fond du bouton
     * @return un bouton Swing
     */
    private JButton creerBouton(String label, Color fond) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("SansSerif", Font.BOLD, 10));
        btn.setForeground(Color.WHITE);
        btn.setBackground(fond);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
