package ca.vinaitsolution.pci.precaution.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Levée saisie d'une précaution de ce patient ; fin et motif de levée sont exigés (ST-04, CA-2). */
public record LeverPrecautionCommande(LocataireId locataire, UUID patient, UUID precaution, Saisie saisie) {

    public record Saisie(Optional<LocalDateTime> fin, Optional<UUID> motifLevee) {

        public Saisie {
            Objects.requireNonNull(fin, "fin");
            Objects.requireNonNull(motifLevee, "motifLevee");
        }
    }
}
