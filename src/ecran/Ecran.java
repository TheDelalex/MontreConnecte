package ecran;

import javax.swing.JPanel;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.util.Optional;

/**
 * Contrat de tout écran de la montre.
 *
 * Un écran réunit ses données ET son affichage : il sait se dessiner lui-même.
 *
 * Pour ajouter un nouvel écran, il suffit d'implémenter cette interface
 * sans toucher au reste du code.
 */
public interface Ecran {

    /** Titre court affiché dans la navigation. */
    String getTitre();

    /**
     * Dessine le contenu de l'écran dans le boîtier de la montre.
     *
     * @param g2  contexte graphique (déjà clippé sur le boîtier)
     * @param boitier forme géométrique du boîtier (pour centrer les éléments)
     */
    void dessiner(Graphics2D g2, Shape boitier);

    /**
     * Retourne le JPanel Swing de l'écran si celui-ci contient des
     * composants interactifs (boutons, etc.).
     * Par défaut : vide
     */
    default Optional<JPanel> getPanelInteractif() {
        return Optional.empty();
    }

    /**
     * Appelé par MontrePanel quand cet écran devient visible.
     * Permet par exemple de démarrer un timer.
     * Par défaut : ne fait rien.
     */
    default void onActivation() {}

    /**
     * Appelé par MontrePanel quand cet écran est masqué (différent de supprimer !!!!)
     * Permet par exemple de suspendre l'affichage d'un timer
     * Par défaut : ne fait rien.
     */
    default void onDesactivation() {}

    /**
     * Appelé quand l'écran est désactivé depuis les paramètres.
     * Permet de réinitialiser l'état interne de l'écran.
     * Par défaut : ne fait rien.
     */
    default void onSuppression() {}
}