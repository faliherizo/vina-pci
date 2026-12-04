package ca.vinaitsolution.pci.mortalite.application.validator;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Cause;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Imputabilite;

import java.util.Optional;

/** Contrôles de la cause et de l'imputabilité saisies, communs à la déclaration (ST-22) et au complément (ST-34). */
public final class ConstatDecesValidation {

    public static final String IMPUTABILITE_REQUISE = "mortalite.imputabilite-requise";
    public static final String IMPUTABILITE_INCONNUE = "mortalite.imputabilite-inconnue";

    private ConstatDecesValidation() {
    }

    /** Cause requise, au plus 250 caractères une fois rognée. */
    public static Optional<ErreurChamp> erreurCause(Optional<String> cause) {
        Optional<String> texte = cause.map(String::strip).filter(valeur -> !valeur.isEmpty());
        if (texte.isEmpty()) {
            return Optional.of(new ErreurChamp("cause", Cause.REQUISE));
        }
        return texte.get().length() > Cause.LONGUEUR_MAXIMALE ? Optional.of(new ErreurChamp("cause", Cause.TROP_LONGUE)) : Optional.empty();
    }

    /** Imputabilité requise et connue de l'énuméré. */
    public static Optional<ErreurChamp> erreurImputabilite(Optional<String> imputabilite) {
        if (imputabilite.isEmpty()) {
            return Optional.of(new ErreurChamp("imputabilite", IMPUTABILITE_REQUISE));
        }
        return Imputabilite.parNom(imputabilite.get()).isPresent()
                ? Optional.empty() : Optional.of(new ErreurChamp("imputabilite", IMPUTABILITE_INCONNUE));
    }
}
