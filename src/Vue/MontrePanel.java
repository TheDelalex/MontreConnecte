package Vue;

import Controleur.EcranControleur;
import Controleur.NavigationControleur;
import Modele.Montre.FondMontre;
import Modele.Montre.FormeMontre;
import Modele.Montre.Montre;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

import java.util.List;

public class MontrePanel extends JPanel {

    private static final int BORDER_WIDTH = 8; // Largeur des bordures
    private static final int CORNER_RADIUS_CARRE = 24; // Courbure des coins en forme carré
    private static final int MARGIN = 20; // Marge
    private static final int BTN_W = 32; // Largeur des boutons latéraux
    private static final int BTN_H = 32; // Hauteur des boutons latéraux
    private static final int BTN_MARGIN_X = 14; // Marge des boutons latéraux

    private final Montre montre;
    private final List<EcranControleur> controleurs;
    private final NavigationControleur navControleur;
    private final JButton btnGauche;
    private final JButton btnDroite;

    public MontrePanel(Montre montre, List<EcranControleur> controleurs) {
        this.montre = montre;
        this.controleurs = controleurs;
        setLayout(null);
        setOpaque(false);

        this.navControleur   = new NavigationControleur(montre, this::repaint);
        this.btnGauche = creerBoutonNav("<", navControleur::previousScreen);
        this.btnDroite = creerBoutonNav(">", navControleur::nextScreen);
        add(btnGauche);
        add(btnDroite);
    }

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

        btnGauche.setBounds(bx + BTN_MARGIN_X, cy - BTN_H / 2, BTN_W, BTN_H);
        btnDroite.setBounds(bx + taille - BTN_MARGIN_X - BTN_W, cy - BTN_H / 2, BTN_W, BTN_H);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();

        FormeMontre forme = montre.getForme();
        FondMontre fond = montre.getBackground();
        int taille = forme.getTaille() * 40;
        int x = (getWidth() - taille) / 2;
        int y = (getHeight() - taille) / 2;

        Shape boitier = buildBoitierShape(forme.getForme(), x, y, taille);
        paintFond(g2, fond, boitier);

        Shape ancienClip = g2.getClip();
        g2.setClip(boitier);
        paintEcranActif(g2, boitier);
        g2.setClip(ancienClip);

        g2.setColor(forme.getCouleur());
        g2.setStroke(new BasicStroke(BORDER_WIDTH));
        g2.draw(boitier);

        g2.dispose();
    }

    private void paintEcranActif(Graphics2D g2, Shape boitier) {
        for (EcranControleur controleur : controleurs) {
            if (controleur.gere(montre.getActiveEcran())) {
                controleur.dessiner(g2, boitier);
                return;
            }
        }
    }

    private Shape buildBoitierShape(FormeMontre.Forme forme, int x, int y, int taille) {
        return switch (forme) {
            case ROND  -> new java.awt.geom.Ellipse2D.Double(x, y, taille, taille);
            case CARRE -> new RoundRectangle2D.Double(x, y, taille, taille,
                    CORNER_RADIUS_CARRE, CORNER_RADIUS_CARRE);
        };
    }

    private void paintFond(Graphics2D g2, FondMontre fond, Shape boitier) {
        g2.setPaint(fond.getColor());
        Shape ancienClip = g2.getClip();
        g2.setClip(boitier);
        g2.fill(boitier);
        g2.setClip(ancienClip);
    }

    // ---------------------------------------------------------------
    // Bouton avec fond semi-transparent dessiné à la main pour éviter
    // les artefacts Swing lors des repaint() (fond bleu système)
    // ---------------------------------------------------------------
    private JButton creerBoutonNav(String label, Runnable action) {
        JButton btn = new JButton(label) {
            private boolean survol = false;

            {
                // On enregistre le survol depuis l'intérieur pour accéder au champ
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { survol = true;  repaint(); }
                    public void mouseExited (MouseEvent e) { survol = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Fond semi-transparent dessiné manuellement — pas de setBackground()
                g2.setColor(survol ? new Color(0, 0, 0, 180) : new Color(0, 0, 0, 110));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

                // Texte centré
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int tx = (getWidth()  - fm.stringWidth(getText())) / 2;
                int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(getText(), tx, ty);

                g2.dispose();
            }
        };

        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setOpaque(false);          // Swing ne peint pas le fond — on le fait nous-mêmes
        btn.setContentAreaFilled(false); // désactive le remplissage Swing
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> action.run());

        return btn;
    }
}