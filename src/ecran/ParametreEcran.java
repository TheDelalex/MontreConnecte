package ecran;

import config.ConfigSauvegarde;
import montre.FormeMontre;
import montre.Montre;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.Optional;

public class ParametreEcran implements Ecran, RepaintAware {

    private static final Color BG_LIGNE = new Color(30,  30,  45,  200);
    private static final Color BG_LIGNE_HOVER = new Color(50,  50,  75,  220);
    private static final Color ACCENT = new Color(255, 140,   0);
    private static final Color TEXTE = new Color(230, 230, 230);

    private static final Color[] COULEURS_FOND = {
            Color.BLUE, Color.PINK, Color.ORANGE, Color.CYAN, Color.MAGENTA
    };
    private static final Color[] COULEURS_CADRE = {
            Color.MAGENTA,  Color.CYAN, Color.RED, Color.GREEN,
            Color.WHITE, Color.LIGHT_GRAY, Color.DARK_GRAY, Color.BLACK
    };

    private final Montre montre;
    private final JPanel panel;
    private Runnable repaint = () -> {};

    public ParametreEcran(Montre montre) {
        this.montre = montre;
        this.panel  = construirePanel();
    }

    @Override public void setRepaint(Runnable r) { this.repaint = r; }
    @Override public String getTitre() { return "Paramètres"; }
    // C'est tricky mais en faite, parametreEcran ne dessine rien, il est entièrement composé de composant interactif
    @Override public void dessiner(Graphics2D g2, Shape b) {}
    @Override public Optional<JPanel> getPanelInteractif() { return Optional.of(panel); }

    private void appliquerEtSauvegarder(Runnable action) {
        action.run();
        ConfigSauvegarde.sauvegarder(montre);
        repaint.run();
    }

    private JPanel construirePanel() {
        JPanel contenu = new JPanel();
        contenu.setLayout(new BoxLayout(contenu, BoxLayout.Y_AXIS));
        contenu.setOpaque(false);
        contenu.add(creerLigneBoutons("Forme de la montre",
                new String[]{"⬤ Rond", "⬛ Carré"},
                new Runnable[]{
                        () -> appliquerEtSauvegarder(() -> montre.getForme().setForme(FormeMontre.Forme.ROND)),
                        () -> appliquerEtSauvegarder(() -> montre.getForme().setForme(FormeMontre.Forme.CARRE))
                }
        ));

        Runnable[] actionsFond = new Runnable[COULEURS_FOND.length];
        for (int i = 0; i < COULEURS_FOND.length; i++) {
            final Color c = COULEURS_FOND[i];
            actionsFond[i] = () -> appliquerEtSauvegarder(() -> montre.getFond().setCouleur(c));
        }
        contenu.add(creerLigneCouleurs("Fond", COULEURS_FOND, actionsFond));

        Runnable[] actionsCadre = new Runnable[COULEURS_CADRE.length];
        for (int i = 0; i < COULEURS_CADRE.length; i++) {
            final Color c = COULEURS_CADRE[i];
            actionsCadre[i] = () -> appliquerEtSauvegarder(() -> montre.getForme().setCouleur(c));
        }
        contenu.add(creerLigneCouleurs("Cadre", COULEURS_CADRE, actionsCadre));

        contenu.add(creerTitre("ÉCRANS ACTIFS"));
        for (Ecran e : montre.getEcrans()) {
            if (e == this) continue;
            contenu.add(creerLigneToggle(e));
        }

        JScrollPane scroll = new JScrollPane(contenu,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER); // On prévoit le cas où on rajoute beaucoup d'écran
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(4, 0));
        scroll.getVerticalScrollBar().setUnitIncrement(12);

        JPanel root = new JPanel(null) {
            @Override
            public void doLayout() {
                int w            = getWidth();
                int h            = getHeight();
                int r            = Math.min(w, h) / 2;
                int contenuW     = (int)(w * 0.65);
                int demi         = contenuW / 2;
                int d            = (int) Math.sqrt(Math.max(0, (long)r*r - (long)demi*demi));
                int offsetY      = r - d + 6;
                int x            = (w - contenuW) / 2;
                int hauteurDispo = h - offsetY * 2;

                // Hauteur réelle du contenu
                int hauteurContenu = Math.min(contenu.getPreferredSize().height, hauteurDispo);

                // Centrage vertical
                int y = offsetY + (hauteurDispo - hauteurContenu) / 2;

                scroll.setBounds(x, y, contenuW, hauteurContenu);
            }
        };
        root.setOpaque(false);
        root.add(scroll);
        return root;
    }

    private JPanel creerTitre(String texte) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 3));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        JLabel l = new JLabel(texte);
        l.setFont(new Font("SansSerif", Font.BOLD, 9));
        l.setForeground(ACCENT);
        p.add(l);
        return p;
    }

    private JPanel creerLigneBoutons(String label, String[] libelles, Runnable[] actions) {
        JPanel ligne = creerLigne();
        ligne.add(creerLabel(label));
        ligne.add(Box.createHorizontalGlue());
        for (int i = 0; i < libelles.length; i++) {
            final int idx = i;
            ligne.add(creerBoutonAction(libelles[i], actions[idx]));
            if (i < libelles.length - 1) ligne.add(Box.createHorizontalStrut(4));
        }
        ligne.add(Box.createHorizontalStrut(8));
        return ligne;
    }

    private JPanel creerLigneCouleurs(String label, Color[] couleurs, Runnable[] actions) {
        JPanel ligne = creerLigne();
        ligne.add(creerLabel(label));
        ligne.add(Box.createHorizontalGlue());

        JPanel pastilles = new JPanel();
        pastilles.setLayout(new BoxLayout(pastilles, BoxLayout.X_AXIS));
        pastilles.setOpaque(false);
        pastilles.add(Box.createVerticalGlue());
        for (int i = 0; i < couleurs.length; i++) {
            pastilles.add(creerPastille(couleurs[i], actions[i]));
            pastilles.add(Box.createHorizontalStrut(3)); // strut après chaque pastille
            if (i < couleurs.length - 1) pastilles.add(Box.createHorizontalStrut(3));
        }
        pastilles.add(Box.createVerticalGlue());

        ligne.add(pastilles);
        return ligne;
    }

    private JPanel creerLigneToggle(Ecran ecran) {
        JPanel ligne = creerLigne();
        ligne.add(creerLabel(ecran.getTitre()));
        ligne.add(Box.createHorizontalGlue());

        JCheckBox checkbox = new JCheckBox();
        checkbox.setSelected(montre.estActif(ecran));
        checkbox.setOpaque(false);
        checkbox.setFocusable(false);
        checkbox.addActionListener(e -> {
            if (montre.estActif(ecran)) montre.desactiverEcran(ecran);
            else montre.activerEcran(ecran);
            ConfigSauvegarde.sauvegarder(montre);
            repaint.run();
        });

        ligne.add(checkbox);
        ligne.add(Box.createHorizontalStrut(8));
        return ligne;
    }

    private JPanel creerLigne() {
        JPanel p = new JPanel() {
            private boolean hover = false;
            {
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hover = true;  repaint(); }
                    public void mouseExited (MouseEvent e) { hover = false; repaint(); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hover ? BG_LIGNE_HOVER : BG_LIGNE);
                g2.fill(new RoundRectangle2D.Float(2, 1, getWidth() - 4, getHeight() - 2, 8, 8));
                g2.dispose();
            }
        };
        p.setLayout(new BoxLayout(p, BoxLayout.X_AXIS));
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(0, 28));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        return p;
    }

    private JLabel creerLabel(String texte) {
        JLabel l = new JLabel(texte);
        l.setFont(new Font("SansSerif", Font.PLAIN, 11));
        l.setForeground(TEXTE);
        l.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
        return l;
    }

    private JButton creerBoutonAction(String label, Runnable action) {
        JButton btn = new JButton(label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(60, 60, 90));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 6, 6));
                g2.setColor(TEXTE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                        (getWidth()  - fm.stringWidth(getText())) / 2,
                        (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        btn.setFont(new Font("SansSerif", Font.BOLD, 10));
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(58, 20));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> action.run());
        return btn;
    }

    private JPanel creerPastille(Color couleur, Runnable action) {
        JPanel p = new JPanel() {
            private boolean hover = false;
            {
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hover = true;  repaint(); }
                    public void mouseExited (MouseEvent e) { hover = false; repaint(); }
                    public void mouseClicked(MouseEvent e) { action.run(); }
                });
                setPreferredSize(new Dimension(16, 16));
                setMaximumSize(new Dimension(16, 16));
                setOpaque(false);
                setFocusable(false);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(couleur);
                g2.fillOval(0, 0, getWidth(), getHeight());
                if (hover) {
                    g2.setColor(new Color(255, 255, 255, 120));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                }
                g2.setColor(new Color(255, 255, 255, 60));
                g2.setStroke(new BasicStroke(1));
                g2.drawOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.dispose();
            }
        };
        return p;
    }
}