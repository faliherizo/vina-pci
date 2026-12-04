package ca.vinaitsolution.pci.locataire.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Collection;
import java.util.Set;

/**
 * Tenants visés par un avis d'arrêt (ST-41, règle 4) : tous, ou au moins un tenant désigné. La liste est bornée : au-delà, l'avis
 * vise en pratique toute la plateforme.
 */
public record CibleAvis(boolean estTousLesLocataires, Set<LocataireId> locataires) {

    static final String CIBLE_VIDE = "locataire.arret.cible-vide";
    static final String TROP_DE_LOCATAIRES = "locataire.arret.trop-de-locataires";
    static final int MAXIMUM_LOCATAIRES = 100;

    public CibleAvis {
        locataires = estTousLesLocataires ? Set.of() : Set.copyOf(locataires);
        if (!estTousLesLocataires && locataires.isEmpty()) {
            throw ValidationEchouee.surLeChamp("locataires", CIBLE_VIDE);
        }
        if (locataires.size() > MAXIMUM_LOCATAIRES) {
            throw ValidationEchouee.surLeChamp("locataires", TROP_DE_LOCATAIRES);
        }
    }

    public static CibleAvis tous() {
        return new CibleAvis(true, Set.of());
    }

    public static CibleAvis designes(Collection<LocataireId> locataires) {
        return new CibleAvis(false, Set.copyOf(locataires));
    }

    public boolean vise(LocataireId locataire) {
        return estTousLesLocataires || locataires.contains(locataire);
    }
}
