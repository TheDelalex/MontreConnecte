package montre;

import ecran.Ecran;
import ecran.ParametreEcran;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Représente une montre connectée.
 *
 * Gère la liste de tous les écrans enregistrés, ainsi qu'un ensemble
 * d'écrans désactivés. La navigation ignore les écrans désactivés.
 * L'écran paramètres ne peut pas être désactivé.
 */
public class Montre {

    private final String nom;
    private final FormeMontre forme;
    private final FondMontre fond;

    private final List<Ecran> ecrans = new ArrayList<>();
    private final Set<Ecran> ecransDesactives = new LinkedHashSet<>();
    private int indexActif = 0;

    public Montre(String nom, FormeMontre forme, FondMontre fond) {
        this.nom = nom;
        this.forme = forme;
        this.fond = fond;
    }

    /**
     * Ajoute un écran à la liste d'écran de la montre
     * @param ecran un écran implémentant Ecran
     */
    public void ajouterEcran(Ecran ecran) {
        if (!ecrans.contains(ecran)) ecrans.add(ecran);
    }

    /**
     * Désactive un écran : il reste enregistré mais est ignoré par la navigation.
     * @param ecran un écran implémentant Ecran
     */
    public void desactiverEcran(Ecran ecran) {
        if (ecran instanceof ParametreEcran) return;
        // On garde toujours au moins un écran actif
        if (ecransActifs().size() <= 1) return;
        ecransDesactives.add(ecran);
        ecran.onSuppression();
        // Si c'était l'écran courant, on passe au suivant
        if (getEcranActif() == ecran) ecranSuivant();
    }

    /**
     * Réactive un écran précédemment désactivé.
     * @param ecran Un écran implémentant Ecran
     */
    public void activerEcran(Ecran ecran) {
        ecransDesactives.remove(ecran);
    }

    /**
     * Vérifie si un écran est actif
     * @param ecran Un écran implémentant Ecran
     * @return Vrai si ecran est actif, faux sinon
     */
    public boolean estActif(Ecran ecran) {
        return !ecransDesactives.contains(ecran);
    }

    /**
     * Navigue vers l'écran suivant. Ignore l'écran inactif
     * La navigation est circulaire : on retourne au premier élément de liste
     * si on navigue à la fin
     */
    public void ecranSuivant() {
        List<Ecran> actifs = ecransActifs();
        if (actifs.size() <= 1) return;
        int idx = actifs.indexOf(getEcranActif());
        Ecran suivant = actifs.get((idx + 1) % actifs.size());
        indexActif = ecrans.indexOf(suivant);
    }

    /** Navigue vers l'écran précédant. Ignore l'écran inactif
     * La navigation est circulaire : on retourne au dernier élément de liste
     * si on navigue au début
     */
    public void ecranPrecedent() {
        List<Ecran> actifs = ecransActifs();
        if (actifs.size() <= 1) return;
        int idx = actifs.indexOf(getEcranActif());
        Ecran precedent = actifs.get((idx - 1 + actifs.size()) % actifs.size());
        indexActif = ecrans.indexOf(precedent);
    }

    public Ecran getEcranActif() {
        if (ecrans.isEmpty()) return null;
        return ecrans.get(indexActif);
    }

    /**
     * Tous les écrans enregistrés (actifs + désactivés).
     */
    public List<Ecran> getEcrans() {
        return Collections.unmodifiableList(ecrans);
    }

    /**
     * Uniquement les écrans actifs.
     */
    public List<Ecran> ecransActifs() {
        List<Ecran> actifs = new ArrayList<>(ecrans);
        actifs.removeAll(ecransDesactives);
        return actifs;
    }


    public String      getNom()   { return nom;   }
    public FormeMontre getForme() { return forme; }
    public FondMontre  getFond()  { return fond;  }
}