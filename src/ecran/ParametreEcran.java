package ecran;

import config.ConfigSauvegarde;
import montre.FormeMontre;
import montre.Montre;

import javax.swing.*;
import java.awt.*;
import java.util.Optional;

public class ParametreEcran implements Ecran, RepaintAware {

    private final Montre montre;
    private final JPanel panel;
    private Runnable repaint = () -> {};

    private static final Color[] COULEURS_FOND = {
            Color.BLUE, Color.PINK, Color.ORANGE, Color.CYAN, Color.MAGENTA
    };
    private static final Color[] COULEURS_CADRE = {
            Color.MAGENTA, Color.CYAN, Color.RED, Color.GREEN,
            Color.WHITE, Color.LIGHT_GRAY, Color.DARK_GRAY, Color.BLACK
    };

    public ParametreEcran(Montre montre) {
        this.montre = montre;
        this.panel  = construirePanel();
    }

    @Override public void setRepaint(Runnable r) { this.repaint = r; }
    @Override public String getTitre()           { return "Paramètres"; }
    @Override public void dessiner(Graphics2D g2, Shape b) {}
    @Override public Optional<JPanel> getPanelInteractif() { return Optional.of(panel); }

    private void appliquerEtSauvegarder(Runnable action) {
        action.run();
        ConfigSauvegarde.sauvegarder(montre);
        repaint.run();
    }

    private JPanel construirePanel() {
        JPanel contenu = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(255, 255, 255, 80));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
            }
        };
        contenu.setLayout(new BoxLayout(contenu, BoxLayout.Y_AXIS));
        contenu.setOpaque(false);

        // Boitier
        contenu.add(creerLabel("BOÎTIER"));

        JPanel ligneForme = new JPanel(new FlowLayout(FlowLayout.CENTER));
        ligneForme.setOpaque(false);
        ligneForme.add(new JLabel("Forme :"));
        JButton btnRond  = new JButton("Rond");
        JButton btnCarre = new JButton("Carré");
        btnRond.setFocusable(false);
        btnCarre.setFocusable(false);
        btnRond.addActionListener(e -> appliquerEtSauvegarder(
                () -> montre.getForme().setForme(FormeMontre.Forme.ROND)));
        btnCarre.addActionListener(e -> appliquerEtSauvegarder(
                () -> montre.getForme().setForme(FormeMontre.Forme.CARRE)));
        ligneForme.add(btnRond);
        ligneForme.add(btnCarre);
        contenu.add(ligneForme);

        contenu.add(creerLigneCouleurs("Fond :",  COULEURS_FOND,  false));
        contenu.add(creerLigneCouleurs("Cadre :", COULEURS_CADRE, true));

        // Ecran actif
        contenu.add(creerLabel("ÉCRANS ACTIFS"));
        for (Ecran e : montre.getEcrans()) {
            if (e == this) continue;
            contenu.add(creerLigneToggle(e));
        }

        // --- Scroll ---
        JScrollPane scroll = new JScrollPane(contenu,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(4, 0));
        scroll.getVerticalScrollBar().setUnitIncrement(12);

        // Root avec doLayout inscrit dans le cercle
        JPanel root = new JPanel(null) {
            @Override
            public void doLayout() {
                int w = getWidth();
                int h = getHeight();
                int r = Math.min(w, h) / 2;

                int contenuW = (int)(w * 0.65);
                int demi = contenuW / 2;
                int d = (int) Math.sqrt(Math.max(0, (long)r*r - (long)demi*demi));
                int offsetY = r - d + 6;

                int x = (w - contenuW) / 2;
                int hauteurDispo = h - offsetY * 2;
                int hauteurContenu = Math.min(contenu.getPreferredSize().height, hauteurDispo);
                int y = offsetY + (hauteurDispo - hauteurContenu) / 2;

                scroll.setBounds(x, y, contenuW, hauteurContenu);
            }
        };
        root.setOpaque(false);
        root.add(scroll);
        return root;
    }


    private JLabel creerLabel(String texte) {
        JLabel l = new JLabel(texte);
        l.setFont(new Font("SansSerif", Font.BOLD, 11));
        l.setForeground(Color.BLACK);
        l.setBorder(BorderFactory.createEmptyBorder(6, 4, 2, 0));
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    private JPanel creerLigneCouleurs(String label, Color[] couleurs, boolean cadre) {
        JPanel ligne = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 2));
        ligne.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setForeground(Color.BLACK);
        ligne.add(l);
        for (Color c : couleurs) {
            JButton btn = new JButton();
            btn.setBackground(c);
            btn.setPreferredSize(new Dimension(18, 18));
            btn.setFocusable(false);
            btn.setBorderPainted(false);
            btn.addActionListener(e -> appliquerEtSauvegarder(() -> {
                if (cadre) montre.getForme().setCouleur(c);
                else       montre.getFond().setCouleur(c);
            }));
            ligne.add(btn);
        }
        return ligne;
    }

    private JPanel creerLigneToggle(Ecran ecran) {
        JPanel ligne = new JPanel(new FlowLayout(FlowLayout.CENTER));
        ligne.setOpaque(false);
        JLabel l = new JLabel(ecran.getTitre());
        l.setForeground(Color.BLACK);
        ligne.add(l);

        JCheckBox checkbox = new JCheckBox();
        checkbox.setSelected(montre.estActif(ecran));
        checkbox.setOpaque(false);
        checkbox.setFocusable(false);
        checkbox.addActionListener(e -> {
            if (montre.estActif(ecran)) montre.desactiverEcran(ecran);
            else                        montre.activerEcran(ecran);
            ConfigSauvegarde.sauvegarder(montre);
            repaint.run();
        });

        ligne.add(checkbox);
        return ligne;
    }
}