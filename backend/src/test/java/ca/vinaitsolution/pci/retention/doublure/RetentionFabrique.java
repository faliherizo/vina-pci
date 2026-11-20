package ca.vinaitsolution.pci.retention.doublure;

import ca.vinaitsolution.pci.retention.domaine.valeur.OperationConservation;
import ca.vinaitsolution.pci.retention.domaine.valeur.OrigineOperation;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.retention.domaine.entite.Purge;
import ca.vinaitsolution.pci.retention.domaine.valeur.CategorieRetention;
import ca.vinaitsolution.pci.retention.domaine.valeur.PurgeId;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** Purges d'exemple et horloge arrêtée. */
public final class RetentionFabrique {

    public static final Instant MAINTENANT = Instant.parse("2026-11-12T03:00:00Z");

    private RetentionFabrique() {
    }

    public static Purge purge(LocataireId locataire, CategorieRetention categorie, Instant le) {
        return new Purge(new PurgeId(UUID.randomUUID()), locataire, categorie, le.minusSeconds(86_400L * 30), 12, le,
                OrigineOperation.tache(OperationConservation.DESTRUCTION));
    }

    public static Horloge horloge() {
        return new Horloge() {
            @Override
            public Instant maintenant() {
                return MAINTENANT;
            }

            @Override
            public LocalDate aujourdhui() {
                return LocalDate.of(2026, 11, 12);
            }
        };
    }
}
