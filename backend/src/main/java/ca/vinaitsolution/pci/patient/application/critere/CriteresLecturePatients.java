package ca.vinaitsolution.pci.patient.application.critere;

import ca.vinaitsolution.pci.patient.domaine.valeur.Empreinte;
import ca.vinaitsolution.pci.patient.domaine.valeur.TypeIdentifiantRef;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/** Critères résolus pour la projection : nom déjà normalisé, identifiant réduit à son empreinte (jamais la valeur). */
public record CriteresLecturePatients(Optional<String> prefixeNomNormalise, Optional<LocalDate> dateNaissance,
                                      Optional<Empreintes> identifiant, CriteresRecherchePatients.Page page) {

    public CriteresLecturePatients {
        Objects.requireNonNull(prefixeNomNormalise, "prefixeNomNormalise");
        Objects.requireNonNull(dateNaissance, "dateNaissance");
        Objects.requireNonNull(identifiant, "identifiant");
        Objects.requireNonNull(page, "page");
    }

    /** Type et empreinte de l'identifiant recherché. */
    public record Empreintes(TypeIdentifiantRef type, Empreinte empreinte) {
    }
}
