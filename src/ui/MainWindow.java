package ui;

import montre.Montre;

import javax.swing.*;
import java.awt.*;

/**
 * Fenêtre principale de l'application.
 * Elle crée le MontrePanel et gère la mise en page globale.
 */
public class MainWindow extends JFrame {

    private final MontrePanel montrePanel;

    public MainWindow(Montre montre) {
        super("Montre Connectée — " + montre.getNom());

        JPanel fond = new JPanel(new GridBagLayout());
        fond.setBackground(Color.BLACK);
        setContentPane(fond);

        this.montrePanel = new MontrePanel(montre);
        fond.add(montrePanel);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setMinimumSize(new Dimension(300, 300));
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public MontrePanel getMontrePanel() { return montrePanel; }
}
