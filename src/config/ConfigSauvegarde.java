package config;

import ecran.Ecran;
import ecran.HeureEcran;
import ecran.HeureEcran.FormatHeure;
import montre.FondMontre;
import montre.FormeMontre;
import montre.Montre;

import java.awt.Color;
import java.io.*;
import java.nio.file.*;
import java.util.Objects;
import java.util.Properties;

/**
 * Gestion de la configuration de la montre
 *
 * Sauvegarde et restaure les paramètres d'apparence dans un fichier
 * "config.txt" au format clé=valeur
 * Utilisation du type Properties, utile pour associer des clefs à des valeurs
 * au sein d'un fichier.
 *
 * Seuls les paramètres d'apparence sont persistés :
 *   - forme du boîtier (ROND / CARRE)
 *   - couleur du fond (R,G,B)
 *   - couleur du cadre (R,G,B)
 *   - format d'heure (H24 / H24_SECONDES / H12 / H12_SECONDES)
 *   - écrans désactivés (liste de titres séparés par des virgules)
 */
public class ConfigSauvegarde {
    private static final String FICHIER = "config.txt";

    // Clés utilisées dans le fichier
    private static final String CLE_FORME = "forme";
    private static final String CLE_FOND_R = "fond.r";
    private static final String CLE_FOND_G = "fond.g";
    private static final String CLE_FOND_B = "fond.b";
    private static final String IS_GRADIENT = "isgradient";
    private static final String CLEF_FOND_R_2 = "fond.r.2";
    private static final String CLEF_FOND_G_2 = "fond.g.2";
    private static final String CLEF_FOND_B_2 = "fond.b.2";
    private static final String CLE_CADRE_R = "cadre.r";
    private static final String CLE_CADRE_G = "cadre.g";
    private static final String CLE_CADRE_B = "cadre.b";
    private static final String CLE_FORMAT_HEURE = "format.heure";
    private static final String CLE_ECRANS_INACTIFS = "ecrans.inactifs";

    /**
     * Sauvegarde la configuration actuelle de la montre dans config.txt.
     * Appelé automatiquement à chaque modification depuis ParametreEcran.
     * @param montre La partie logique de la montre
     */
    public static void sauvegarder(Montre montre) {
        // Le type Properties
        Properties props = new Properties();

        // Forme
        props.setProperty(CLE_FORME, montre.getForme().getForme().name());

        // Couleur fond
        // On prend le RGB, dans le cas où nous avons des couleurs qui n'existe pas
        // dans les constantes de Color
        Color fond = montre.getFond().getCouleur();
        props.setProperty(CLE_FOND_R, String.valueOf(fond.getRed()));
        props.setProperty(CLE_FOND_G, String.valueOf(fond.getGreen()));
        props.setProperty(CLE_FOND_B, String.valueOf(fond.getBlue()));

        // Si couleur fond est gradient
        if (montre.getFond().isGradient()) {
            Color fond2 = montre.getFond().getCouleur2();
            props.setProperty(IS_GRADIENT, "O");
            props.setProperty(CLEF_FOND_R_2, String.valueOf(fond2.getRed()));
            props.setProperty(CLEF_FOND_G_2, String.valueOf(fond2.getGreen()));
            props.setProperty(CLEF_FOND_B_2, String.valueOf(fond2.getBlue()));
        }
        else {
            props.setProperty(IS_GRADIENT, "N");
        }

        // Couleur cadre
        Color cadre = montre.getForme().getCouleur();
        props.setProperty(CLE_CADRE_R, String.valueOf(cadre.getRed()));
        props.setProperty(CLE_CADRE_G, String.valueOf(cadre.getGreen()));
        props.setProperty(CLE_CADRE_B, String.valueOf(cadre.getBlue()));

        // Format heure (premier HeureEcran trouvé)
        for (Ecran e : montre.getEcrans()) {
            if (e instanceof HeureEcran heure) {
                props.setProperty(CLE_FORMAT_HEURE, heure.getFormat().name());
                break;
            }
        }

        // Écrans désactivés (on stocke leurs titres)
        StringBuilder inactifs = new StringBuilder();
        for (Ecran e : montre.getEcrans()) {
            if (!montre.estActif(e)) {
                if (!inactifs.isEmpty()) inactifs.append(",");
                inactifs.append(e.getTitre());
            }
        }
        props.setProperty(CLE_ECRANS_INACTIFS, inactifs.toString());

        // on écrit dans le fichier
        try (Writer w = Files.newBufferedWriter(Path.of(FICHIER))) {
            props.store(w, "Configuration de la montre connectée");
        } catch (IOException ex) {
            System.err.println("Impossible de sauvegarder la config : " + ex.getMessage());
        }
    }

    /**
     * Charge config.txt si il existe et applique la configuration à la montre.
     * Si le fichier n'existe pas ou est illisible, rien n'est modifié.
     * @param montre La partie logique de la montre
     */
    public static void charger(Montre montre) {
        Path chemin = Path.of(FICHIER);
        if (!Files.exists(chemin)) return;

        Properties props = new Properties();
        try (Reader r = Files.newBufferedReader(chemin)) {
            props.load(r);
        } catch (IOException ex) {
            System.err.println("Impossible de lire la config : " + ex.getMessage());
            return;
        }

        // Forme
        String forme = props.getProperty(CLE_FORME);
        if (forme != null) {
            try {
                montre.getForme().setForme(FormeMontre.Forme.valueOf(forme));
            } catch (IllegalArgumentException ignored) {}
        }

        // Couleur fond
        String isgradient = props.getProperty(IS_GRADIENT);
        if (Objects.equals(isgradient, "O")) {
            Color fondCouleur1 = lireCouleur(props, CLE_FOND_R, CLE_FOND_G, CLE_FOND_B);
            Color fondCouleur2 = lireCouleur(props, CLEF_FOND_R_2, CLEF_FOND_G_2, CLEF_FOND_B_2);
            if ((fondCouleur1 != null) && (fondCouleur2 != null)) montre.getFond().setGradient(fondCouleur1, fondCouleur2);
        }
        else {
            Color fondCouleur = lireCouleur(props, CLE_FOND_R, CLE_FOND_G, CLE_FOND_B);
            if (fondCouleur != null) montre.getFond().setCouleur(fondCouleur);
        }

        // Couleur cadre
        Color cadreCouleur = lireCouleur(props, CLE_CADRE_R, CLE_CADRE_G, CLE_CADRE_B);
        if (cadreCouleur != null) montre.getForme().setCouleur(cadreCouleur);

        // Format heure
        String format = props.getProperty(CLE_FORMAT_HEURE);
        if (format != null) {
            FormatHeure fmt = FormatHeure.valueOf(format);
            for (Ecran e : montre.getEcrans()) {
                if (e instanceof HeureEcran heure) {
                    heure.setFormat(fmt);
                    break;
                }
            }
        }

        // Écrans désactivés
        // On récupère les écrans et on les désactive car, par défaut, tout les écrans sont activés sur la montre
        String inactifsStr = props.getProperty(CLE_ECRANS_INACTIFS, "");
        if (!inactifsStr.isBlank()) {
            String[] titresInactifs = inactifsStr.split(",");
            for (String titre : titresInactifs) {
                String t = titre.trim();
                for (Ecran e : montre.getEcrans()) {
                    if (e.getTitre().equals(t)) {
                        montre.desactiverEcran(e);
                        break;
                    }
                }
            }
        }
    }

    /**
     * A partir d'une suite de chaîne représentant un code RGB, renvoie un java.awt.Color respondant à la
     * couleur.
     * @param props Properties représentant le fichier de configuration
     * @param cleR Chaine représetant le rouge
     * @param cleG Chaine représentant le vert
     * @param cleB Chaine représetnant le bleu
     * @return Color combinant cleR, cleG et cleB
     */
    private static Color lireCouleur(Properties props, String cleR, String cleG, String cleB) {
        int r = Integer.parseInt(props.getProperty(cleR, "-1"));
        int g = Integer.parseInt(props.getProperty(cleG, "-1"));
        int b = Integer.parseInt(props.getProperty(cleB, "-1"));
        if (r < 0 || g < 0 || b < 0) return null;
        return new Color(r, g, b);
    }
}
