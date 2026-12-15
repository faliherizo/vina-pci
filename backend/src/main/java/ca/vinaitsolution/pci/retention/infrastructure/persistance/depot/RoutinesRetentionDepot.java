package ca.vinaitsolution.pci.retention.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import org.hibernate.procedure.ProcedureCall;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

/**
 * Seules voies de destruction, d'archivage et de disposition (ADR 0015, ADR 0031) : un appel de routine portable, rendu
 * {@code select retention.purger(…)} sur PostgreSQL (fonction) et {@code {?=call retention.purger(…)}} sur SQL Server (procédure).
 * Le volume traité est lu comme jeu de résultats sur les deux moteurs : Hibernate ne rend le code de retour d'une procédure SQL Server
 * que comme paramètre de sortie, d'où le {@code SELECT} final des procédures. Le dialecte choisit la syntaxe ; aucun SQL natif ici.
 */
@Component
public class RoutinesRetentionDepot {

    /** Routines de la base, chacune bornée à un lot d'une catégorie du tenant de la transaction. */
    public enum Routine {
        PURGER("retention.purger"), ARCHIVER("retention.archiver"), DISPOSER("retention.disposer");

        private final String nom;

        Routine(String nom) {
            this.nom = nom;
        }
    }

    /** Tenant, catégorie, date limite et taille d'un lot. */
    public record Lot(LocataireId locataire, String categorie, Instant avant, int limite) {
    }

    private final EntityManager entites;

    public RoutinesRetentionDepot(EntityManager entites) {
        this.entites = entites;
    }

    public int executer(Routine routine, Lot lot) {
        ProcedureCall appel = entites.createStoredProcedureQuery(routine.nom).unwrap(ProcedureCall.class);
        appel.markAsFunctionCall(Integer.class);
        appel.registerStoredProcedureParameter(1, String.class, ParameterMode.IN).setParameter(1, lot.categorie());
        appel.registerStoredProcedureParameter(2, UUID.class, ParameterMode.IN).setParameter(2, lot.locataire().valeur());
        appel.registerStoredProcedureParameter(3, OffsetDateTime.class, ParameterMode.IN)
                .setParameter(3, OffsetDateTime.ofInstant(lot.avant(), ZoneOffset.UTC));
        appel.registerStoredProcedureParameter(4, Integer.class, ParameterMode.IN).setParameter(4, lot.limite());
        return ((Number) appel.getSingleResult()).intValue();
    }
}
