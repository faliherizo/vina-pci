package ca.vinaitsolution.pci.evenement.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.evenement.domaine.valeur.FormulaireId;

import java.util.Objects;
import java.util.Set;

/**
 * Formulaires d'événement dont la saisie déclenche une alerte de complication (ST-23, ADR 0035, H-2) : désignés par le tenant, aucun
 * par défaut, au plus {@value #MAXIMUM}.
 */
public record AlertesComplication(LocataireId locataire, Set<FormulaireId> formulaires) {

    public static final int MAXIMUM = 20;
    public static final String TROP_DE_FORMULAIRES = "evenement.alertes.trop-de-formulaires";

    public AlertesComplication {
        Objects.requireNonNull(locataire, "locataire");
        formulaires = Set.copyOf(formulaires);
        if (formulaires.size() > MAXIMUM) {
            throw ValidationEchouee.surLeChamp("formulaires", TROP_DE_FORMULAIRES);
        }
    }

    public static AlertesComplication aucune(LocataireId locataire) {
        return new AlertesComplication(locataire, Set.of());
    }

    public boolean declenche(FormulaireId formulaire) {
        return formulaires.contains(formulaire);
    }
}
