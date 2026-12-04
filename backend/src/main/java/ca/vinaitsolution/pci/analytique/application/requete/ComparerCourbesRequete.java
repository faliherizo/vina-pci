package ca.vinaitsolution.pci.analytique.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Comparaison de courbes (ST-35) : programme, mode, installations demandées (vide : toute la portée), période et pas saisis. */
public record ComparerCourbesRequete(LocataireId locataire, Optional<UUID> programme, Optional<String> mode, List<UUID> installations,
                                     Optional<LocalDate> debut, Optional<LocalDate> fin, Optional<String> granularite) {

    public ComparerCourbesRequete {
        installations = List.copyOf(installations);
    }
}
