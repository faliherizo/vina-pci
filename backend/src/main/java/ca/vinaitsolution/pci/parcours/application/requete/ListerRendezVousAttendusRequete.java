package ca.vinaitsolution.pci.parcours.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Objects;

/** Porteurs attendus en clinique du tenant (ST-51, UI-92), page demandée. */
public record ListerRendezVousAttendusRequete(LocataireId locataire, Pagination pagination) {

    public ListerRendezVousAttendusRequete {
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(pagination, "pagination");
    }
}
