package ecran;

import config.ConfigSauvegarde;
import montre.FormeMontre;
import montre.Montre;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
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

    // Paires de couleurs pour les dégradés [couleur1, couleur2]
    private static final Color[][] GRADIENTS_FOND = {
            { Color.BLUE, Color.BLACK },
            { Color.MAGENTA, Color.BLUE },
            { Color.ORANGE, Color.RED },
            { Color.CYAN, Color.BLUE },
            { Color.PINK, Color.MAGENTA},
    };

    private final ArrayList<JCheckBox> checkboxes = new ArrayList<>();

    public ParametreEcran(Montre montre) {
        this.montre = montre;
        this.panel = construirePanel();
    }

    @Override public void setRepaint(Runnable r) { this.repaint = r; }
    @Override public String getTitre() { return "Paramètres"; }
    @Override public void dessiner(Graphics2D g2, Shape b) {}
    @Override public Optional<JPanel> getPanelInteractif() { return Optional.of(panel); }

    @Override
    public void onActivation() {
        int i = 0;
        for (Ecran e : montre.getEcrans()) {
            if (e == this) continue;
            checkboxes.get(i).setSelected(montre.estActif(e));
            i++;
        }
    }

    /**
     * Méthode qui applique le paramètre choisi et le sauvegarde
     * @param action l'action à exécuter
     */
    private void appliquerEtSauvegarder(Runnable action) {
        action.run();
        ConfigSauvegarde.sauvegarder(montre);
        repaint.run();
    }

    /**
     * Construis le panel accueillant tout les paramètres
     * @return JPanel contenant chaque catégories des paramètres
     */
    private JPanel construirePanel() {
        JPanel contenu = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 80));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
            }
        };
        contenu.setLayout(new BoxLayout(contenu, BoxLayout.Y_AXIS));
        contenu.setOpaque(false);

        // Boîtier
        contenu.add(creerLabel("BOÎTIER"));

        JPanel ligneForme = new JPanel(new FlowLayout(FlowLayout.CENTER));
        ligneForme.setOpaque(false);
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

        // Couleurs unies du fond
        contenu.add(creerLabel("Fond"));
        contenu.add(creerLigneCouleurs(COULEURS_FOND, false));

        // Dégradés du fond
        contenu.add(creerLabel("Dégradés"));
        contenu.add(creerLigneGradients());

        // Couleurs du cadre
        contenu.add(creerLabel("Cadre"));
        contenu.add(creerLigneCouleurs(COULEURS_CADRE, true));

        // Écrans actifs
        contenu.add(creerLabel("ÉCRANS ACTIFS"));
        for (Ecran e : montre.getEcrans()) {
            if (e == this) continue;
            contenu.add(creerLigneToggle(e));
        }

        // Scroll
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

    /**
     * Crée un label
     * @param texte
     * @return JLabel
     */
    private JLabel creerLabel(String texte) {
        JLabel l = new JLabel(texte);
        l.setFont(new Font("SansSerif", Font.BOLD, 11));
        l.setForeground(Color.BLACK);
        l.setBorder(BorderFactory.createEmptyBorder(6, 4, 2, 0));
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    /**
     * Crée une ligne avec des éléments carrés possédant des couleurs
     * @param couleurs la liste de couleur à afficher
     * @param cadre si la ligne concerne le cadre de la montre ou non
     * @return JPanel représantant la ligne de couleurs
     */
    private JPanel creerLigneCouleurs(Color[] couleurs, boolean cadre) {
        JPanel ligne = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 2));
        ligne.setOpaque(false);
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

    /**
     * Crée une ligne avec des éléments carrés possédant des couleurs gradient
     * @return JPanel représentant la ligne de couleurs gradient
     */
    private JPanel creerLigneGradients() {
        JPanel ligne = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 2));
        ligne.setOpaque(false);
        for (Color[] paire : GRADIENTS_FOND) {
            // Bouton avec dégradé dessiné manuellement
            JButton btn = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setPaint(new GradientPaint(0, 0, paire[0], getWidth(), getHeight(), paire[1]));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.dispose();
                }
            };
            btn.setPreferredSize(new Dimension(28, 18));
            btn.setFocusable(false);
            btn.setBorderPainted(false);
            btn.setContentAreaFilled(false);
            btn.addActionListener(e -> appliquerEtSauvegarder(
                    () -> montre.getFond().setGradient(paire[0], paire[1])));
            ligne.add(btn);
        }
        return ligne;
    }

    /**
     * Crée une ligne d'élément avec des checkbox
     * @param ecran l'écran avec sa checkbox associé
     * @return JPanel représentant la ligne
     */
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
            else montre.activerEcran(ecran);
            ConfigSauvegarde.sauvegarder(montre);
            repaint.run();
        });
        checkboxes.add(checkbox); // On stocke la référence
        ligne.add(checkbox);
        return ligne;
    }
}