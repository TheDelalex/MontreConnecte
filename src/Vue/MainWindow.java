package Vue;

import Controleur.EcranControleur;
import Modele.Montre.Montre;

import javax.swing.*;
import java.awt.*;

import java.util.ArrayList;
import java.util.List;

public class MainWindow extends JFrame {

    private final MontrePanel montrePanel;

    public MainWindow(Montre montre, List<EcranControleur> controleurs) {
        super("Montre Connectée");

        // Les GridBagLayout sont vraiment puissant mais pas évident à utiliser
        // On a l'avantage de la liberté sur le placement et le contrôle de notre component, ce qui le...
        // ...rend pas évident à utiliser.
        // On part là-dessus du coup :(
        JPanel contentPane = new JPanel(new GridBagLayout());
        contentPane.setBackground(Color.BLACK);
        setContentPane(contentPane);

        this.montrePanel = new MontrePanel(montre, controleurs);
        contentPane.add(montrePanel);

        setDefaultCloseOperation((JFrame.EXIT_ON_CLOSE));
        pack();
        setMinimumSize(new Dimension(300, 300));
        setLocationRelativeTo(null); // On centre à l'écran
        setVisible(true);
    }

    public MontrePanel getMontrePanel() { return montrePanel; }

}
