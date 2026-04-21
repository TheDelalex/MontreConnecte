package ecran.rendu;

import ecran.HeureEcran.FormatHeure;

import java.awt.*;
import java.time.LocalTime;

/**
 * Stratégie de rendu pour HeureEcran.
 *
 * Pour ajouter un nouveau style d'affichage (rétro, binaire, etc.),
 * il suffit d'implémenter cette interface — HeureEcran n'a pas besoin d'être modifié.
 */
public interface RenduHeure {
    void dessiner(Graphics2D g2, Shape boitier, LocalTime heure, FormatHeure format);
}