package ca.vinaitsolution.pci.precaution.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Déclaration saisie pour ce patient ; un champ absent est refusé sur ce champ (ST-04, règle 6). */
public record DeclarerPrecautionCommande(LocataireId locataire, UUID patient, Saisie saisie) {

    public record Saisie(Optional<UUID> installation, Optional<UUID> type, Optional<UUID> motif,
                         Optional<LocalDateTime> debut) {

        public Saisie {
            Objects.requireNonNull(installation, "installation");
            Objects.requireNonNull(type, "type");
            Objects.requireNonNull(motif, "motif");
            Objects.requireNonNull(debut, "debut");
        }
    }
}
