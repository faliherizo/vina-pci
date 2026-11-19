package ca.vinaitsolution.pci.surveillance.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Optional;
import java.util.UUID;

public record ListerCasRequete(LocataireId locataire, Optional<UUID> patient, Pagination pagination, Optional<String> acquisition) {

    /** Registre sans filtre d'acquisition. */
    public ListerCasRequete(LocataireId locataire, Optional<UUID> patient, Pagination pagination) {
        this(locataire, patient, pagination, Optional.empty());
    }
}
