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

    private void naviguer(int direction) {
        Ecran avant = montre.getEcranActif();
        if (direction > 0) montre.ecranSuivant();
        else               montre.ecranPrecedent();
        Ecran apres = montre.getEcranActif();

        if (avant != apres) {
            if (avant != null) avant.onDesactivation();
            if (apres != null) apres.onActivation();
            ecranCourant = apres;
        }
        rafraichir();
    }

    private void activerEcranActif() {
        ecranCourant = montre.getEcranActif();
        if (ecranCourant != null) ecranCourant.onActivation();
    }

    // ----------------------------------------------------------------
    // Rafraîchissement
    // ----------------------------------------------------------------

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

    // ----------------------------------------------------------------
    // Layout
    // ----------------------------------------------------------------

    @Override
    public Dimension getPreferredSize() {
        int taille = montre.getForme().getTaille() * 40;
        return new Dimension(taille + MARGIN * 2, taille + MARGIN * 2);
    }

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

    // ----------------------------------------------------------------
    // Dessin
    // ----------------------------------------------------------------

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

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

    private Shape construireBoitier(FormeMontre.Forme forme, int x, int y, int taille) {
        return switch (forme) {
            case ROND  -> new java.awt.geom.Ellipse2D.Double(x, y, taille, taille);
            case CARRE -> new RoundRectangle2D.Double(x, y, taille, taille, CORNER_RADIUS, CORNER_RADIUS);
        };
    }

    private void peindreFond(Graphics2D g2, FondMontre fond, Shape boitier) {
        g2.setPaint(fond.getCouleur());
        Shape ancienClip = g2.getClip();
        g2.setClip(boitier);
        g2.fill(boitier);
        g2.setClip(ancienClip);
    }

    // ----------------------------------------------------------------
    // Injection repaint
    // ----------------------------------------------------------------

    private void injecterRepaint(Ecran e) {
        if (e instanceof RepaintAware) ((RepaintAware) e).setRepaint(this::rafraichir);
    }

    // ----------------------------------------------------------------
    // Boutons de navigation
    // ----------------------------------------------------------------

    private JButton creerBoutonNav(String label, Runnable action) {
        JButton btn = new JButton(label) {
            private boolean survol = false;
            {
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { survol = true;  repaint(); }
                    public void mouseExited (MouseEvent e) { survol = false; repaint(); }
                });
            }
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(survol ? new Color(0, 0, 0, 180) : new Color(0, 0, 0, 110));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                        (getWidth()  - fm.stringWidth(getText())) / 2,
                        (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> action.run());
        return btn;
    }
}