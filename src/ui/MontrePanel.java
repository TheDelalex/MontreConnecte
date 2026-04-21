package ui;

import ecran.Ecran;
import ecran.RepaintAware;
import montre.FondMontre;
import montre.FormeMontre;
import montre.Montre;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Area;
import java.awt.geom.RoundRectangle2D;

public class MontrePanel extends JPanel {

    private static final int BORDER_WIDTH = 8;
    private static final int CORNER_RADIUS = 24;
    private static final int MARGIN = 20;
    private static final int BTN_W = 32;
    private static final int BTN_H = 32;
    private static final int BTN_MARGIN_X = 14;

    private final Montre montre;
    private final JButton btnGauche;
    private final JButton btnDroite;

    private Ecran ecranCourant = null;

    public MontrePanel(Montre montre) {
        this.montre = montre;
        setLayout(null);
        setOpaque(false);

        btnGauche = creerBoutonNav("<", () -> naviguer(-1));
        btnDroite = creerBoutonNav(">", () -> naviguer(+1));
        add(btnGauche);
        add(btnDroite);

        for (Ecran e : montre.getEcrans()) injecterRepaint(e);

        for (Ecran e : montre.getEcrans()) {
            e.getPanelInteractif().ifPresent(p -> {
                p.setVisible(false);
                add(p);
            });
        }

        activerEcranActif();
    }

    /**
     * Gère la partie visuelle d'une navigation dans la montre
     * @param direction indique si on avance (+1) ou si on recule (-1)
     */
    private void naviguer(int direction) {
        Ecran avant = montre.getEcranActif();
        if (direction > 0) montre.ecranSuivant();
        else montre.ecranPrecedent();
        Ecran apres = montre.getEcranActif();

        if (avant != apres) {
            if (avant != null) avant.onDesactivation();
            if (apres != null) apres.onActivation();
            ecranCourant = apres;
        }
        rafraichir();
    }

    /**
     * Active l'écran actif
     */
    private void activerEcranActif() {
        ecranCourant = montre.getEcranActif();
        if (ecranCourant != null) ecranCourant.onActivation();
    }

    /**
     * Rafraichit l'affichage de l'écran actif
     */
    public void rafraichir() {
        Ecran actif = montre.getEcranActif();

        if (ecranCourant != actif) {
            if (ecranCourant != null) ecranCourant.onDesactivation();
            if (actif        != null) actif.onActivation();
            ecranCourant = actif;
        }

        for (Ecran e : montre.getEcrans()) {
            e.getPanelInteractif().ifPresent(p -> p.setVisible(e == actif));
        }

        revalidate();
        repaint();
    }

    /**
     * Indique la taille souhaité à Swing
     * @return une Dimension représentant la taille voulu
     */
    @Override
    public Dimension getPreferredSize() {
        int taille = montre.getForme().getTaille() * 40;
        return new Dimension(taille + MARGIN * 2, taille + MARGIN * 2);
    }

    /**
     * Mets en place le layout de la montre
     */
    @Override
    public void doLayout() {
        super.doLayout();
        int taille = montre.getForme().getTaille() * 40;
        int bx = (getWidth()  - taille) / 2;
        int by = (getHeight() - taille) / 2;
        int cy = by + taille / 2;

        btnGauche.setBounds(bx + BTN_MARGIN_X,                  cy - BTN_H / 2, BTN_W, BTN_H);
        btnDroite.setBounds(bx + taille - BTN_MARGIN_X - BTN_W, cy - BTN_H / 2, BTN_W, BTN_H);

        for (Ecran e : montre.getEcrans()) {
            e.getPanelInteractif().ifPresent(p -> p.setBounds(bx, by, taille, taille));
        }
    }

    /**
     * Dessine la montre.
     * @param g contexte graphique
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();

        FormeMontre forme  = montre.getForme();
        FondMontre  fond   = montre.getFond();
        int taille = forme.getTaille() * 40;
        int x = (getWidth()  - taille) / 2;
        int y = (getHeight() - taille) / 2;

        Shape boitier = construireBoitier(forme.getForme(), x, y, taille);

        peindreFond(g2, fond, boitier);

        Shape ancienClip = g2.getClip();
        g2.setClip(boitier);
        Ecran actif = montre.getEcranActif();
        if (actif != null) {
            // On translate g2 pour que les écrans travaillent toujours
            // avec (0,0) = coin haut-gauche du boîtier, comme les panels interactifs.
            g2.translate(x, y);
            Shape boitierLocal = construireBoitier(forme.getForme(), 0, 0, taille);
            actif.dessiner(g2, boitierLocal);
            g2.translate(-x, -y);
        }
        g2.setClip(ancienClip);

        g2.setColor(forme.getCouleur());
        g2.setStroke(new BasicStroke(BORDER_WIDTH));
        g2.draw(boitier);

        g2.dispose();
    }

    /**
     * Construit la forme de la montre
     * @param forme forme géométrique
     * @param x abscisse
     * @param y ordonnée
     * @param taille taille de la montre
     * @return
     */
    private Shape construireBoitier(FormeMontre.Forme forme, int x, int y, int taille) {
        return switch (forme) {
            case ROND  -> new java.awt.geom.Ellipse2D.Double(x, y, taille, taille);
            case CARRE -> new RoundRectangle2D.Double(x, y, taille, taille, CORNER_RADIUS, CORNER_RADIUS);
        };
    }

    /**
     * Peind le fond de la montre
     * @param g2 contexte graphique
     * @param fond couleur de fond
     * @param boitier boitier de la montre
     */
    private void peindreFond(Graphics2D g2, FondMontre fond, Shape boitier) {
        Rectangle b = boitier.getBounds();
        if (fond.isGradient()) {
            g2.setPaint(new GradientPaint(b.x, b.y, fond.getCouleur(),
                    b.x + b.width, b.y+b.height, fond.getCouleur2()));
        } else {
            g2.setPaint(fond.getCouleur());
        }
        Shape ancienClip = g2.getClip();
        g2.setClip(boitier);
        g2.fill(boitier);
        g2.setClip(ancienClip);
    }

    /**
     * Injecte le repaint de la montre à ecran s'il implémente RepaintAware
     * @param e un écran
     */
    private void injecterRepaint(Ecran e) {
        if (e instanceof RepaintAware) ((RepaintAware) e).setRepaint(this::rafraichir);
    }

    /**
     * Crée les boutons de navigation
     * @param label texte dans le bouton
     * @param action action du bouton
     * @return
     */
    private JButton creerBoutonNav(String label, Runnable action) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(50,50,50));
        btn.setOpaque(true);
        btn.setFocusable(false);
        btn.setBorderPainted(false);
        // On supprime la marge par défaut de Swing pour que le texte puisse s'afficher
        btn.setMargin(new Insets(0,0,0,0));
        btn.addActionListener(e -> action.run());
        return btn;
    }
}