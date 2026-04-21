package ecran;

import ecran.rendu.RenduAnalogique;
import ecran.rendu.RenduDigital;
import ecran.rendu.RenduHeure;
import montre.Montre;

import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;
import java.util.Optional;

public class HeureEcran implements Ecran, RepaintAware {

    public enum FormatHeure {
        H24          ("HH:mm",      "24h"),
        H24_SECONDES ("HH:mm:ss",   "24h+s"),
        H12          ("hh:mm a",    "12h"),
        H12_SECONDES ("hh:mm:ss a", "12h+s");

        public final String pattern;
        public final String label;
        FormatHeure(String pattern, String label) {
            this.pattern = pattern;
            this.label   = label;
        }
    }

    private static final int REFRESH_MS = 100;
    private static final int BTN_BASCULE_W = 110;
    private static final int BTN_BASCULE_H = 22;
    private static final int BTN_MARGIN = 50;
    private static final Color COULEUR_ACTIF = new Color(255, 140, 0);
    private static final Color COULEUR_INACTIF = new Color(40, 40, 40, 200);

    private RenduHeure renduCourant;
    private final RenduHeure renduDigital    = new RenduDigital();
    private final RenduHeure renduAnalogique = new RenduAnalogique();

    private FormatHeure format;
    private FormatHeure formatDigital;
    private final Montre montre;

    private Runnable repaint = () -> {};
    private Timer    timer   = null;

    private final JPanel    panel;
    private final JPanel    panelFormats;
    private final JButton   btnBasculer;
    private final JButton[] btnsFormat = new JButton[FormatHeure.values().length];

    public HeureEcran(FormatHeure format, Montre montre) {
        this.format = format;
        this.formatDigital = format;
        this.renduCourant = renduDigital;
        this.montre = montre;

        // Bouton bascule digital/analogique
        btnBasculer = creerBouton("Analogique", new Color(40, 40, 40, 210));
        btnBasculer.addActionListener(e -> basculerRendu());

        // Boutons de format dans une grille 2 colonnes
        panelFormats = new JPanel(new GridLayout(0, 2, 4, 4));
        panelFormats.setOpaque(false);
        FormatHeure[] formats = FormatHeure.values();
        for (int i = 0; i < formats.length; i++) {
            FormatHeure fmt = formats[i];
            btnsFormat[i] = creerBouton(fmt.label, COULEUR_INACTIF);
            btnsFormat[i].addActionListener(e -> setFormat(fmt));
            panelFormats.add(btnsFormat[i]);
        }

        // Panel principal à positionnement manuel
        panel = new JPanel(null);
        panel.setOpaque(false);
        panel.add(btnBasculer);
        panel.add(panelFormats);

        syncBoutonsFormat();
    }

    /**
     * Etablit le format d'affichage de l'heure
     * En format analogique, il n'y a pas de différence entre le format 24h et 12h
     * @param format le format voulu
     */
    public void setFormat(FormatHeure format) {
        this.formatDigital = format;
        if (renduCourant == renduAnalogique) {
            if (format == FormatHeure.H24) format = FormatHeure.H12;
            if (format == FormatHeure.H24_SECONDES) format = FormatHeure.H12_SECONDES;
        }
        this.format = format;
        syncBoutonsFormat();
        repaint.run();
    }

    /**
     * Renvoie le format actuel
     * @return un FormatHeure étant le format actuel
     */
    public FormatHeure getFormat() { return format; }

    /**
     * Bascule entre le rendu digital et analogique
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
    @Override public void setRepaint(Runnable r) { this.repaint = r; }
    @Override public String getTitre() { return "Heure"; }

    /**
     * Active le rafraichissement rapide de l'écran
     */
    @Override
    public void onActivation() {
        timer = new Timer(REFRESH_MS, e -> repaint.run());
        timer.start();
    }

    /**
     * Désactive le rafraichissement rapide de l'écran
     */
    @Override
    public void onDesactivation() {
        if (timer != null) { timer.stop(); timer = null; }
    }

    /**
     * Dessine l'écran de l'heure, en fonction de son format
     * @param g2 contexte graphique
     * @param boitier forme géométrique du boîtier (pour centrer les éléments)
     */
    @Override
    public void dessiner(Graphics2D g2, Shape boitier) {
        renduCourant.dessiner(g2, boitier, LocalTime.now(), format);
        positionnerBoutons(boitier);
    }

    /**
     * Positionne les boutons de l'heure (changement de format et changement de rendu)
     * @param boitier forme géométrique du boîtier
     */
    private void positionnerBoutons(Shape boitier) {
        Rectangle b = boitier.getBounds();
        int panelW  = b.width;
        int panelH  = b.height;

        // Bouton bascule centré en bas
        int basculerX = (panelW - BTN_BASCULE_W) / 2;
        int basculerY = panelH - BTN_BASCULE_H - BTN_MARGIN;
        btnBasculer.setBounds(basculerX, basculerY, BTN_BASCULE_W, BTN_BASCULE_H);

        // Grille de formats : taille basée sur getPreferredSize() des boutons
        int btnW = 0;
        int btnH = 0;
        for (JButton btn : btnsFormat) {
            btnW = Math.max(btnW, btn.getPreferredSize().width) + 10;
            btnH = Math.max(btnH, btn.getPreferredSize().height);
        }
        int grilleW = btnW * 2 + 4;
        int grilleH = btnH * 2 + 4;
        int grilleX = (panelW - grilleW) / 2;
        int grilleY = basculerY - grilleH - 6;
        panelFormats.setBounds(grilleX, grilleY, grilleW, grilleH);
    }

    /**
     * Synchronise les boutons avec l'état de l'heure (Format et rendu)
     */
    private void syncBoutonsFormat() {
        FormatHeure[] formats = FormatHeure.values();
        for (int i = 0; i < formats.length; i++) {
            btnsFormat[i].setBackground(
                    formats[i] == formatDigital ? COULEUR_ACTIF : COULEUR_INACTIF);
        }
    }

    /**
     * Crée des boutons
     * @param label Texte affiché dans le bouton
     * @param fond Couleur de fond du bouton
     * @return un JButton sans interaction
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