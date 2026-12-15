package ca.vinaitsolution.pci.conventions;

import java.util.Map;
import java.util.Set;

/**
 * Dette de portabilité recensée au 4 décembre 2026 (ADR 0039) : fichiers qui lient encore la plateforme à PostgreSQL. Chaque entrée
 * est tolérée nommément, avec les constructions qu'elle emploie, jusqu'à sa migration vers Spring Data (JPQL, méthodes dérivées)
 * ou vers le dialecte d'un moteur ; la liste ne fait que diminuer (cliquet vérifié par {@link PortabiliteSgbdTest}).
 */
final class DettePortabiliteSgbd {

    /** Fichier → constructions PostgreSQL tolérées, en attente de migration (motif : SQL natif écrit avant l'ADR 0039). */
    static final Map<String, String> SQL_POSTGRESQL = Map.ofEntries(
            Map.entry("evenement/infrastructure/persistance/sql/RapportEvenementsSql.java", "LIMIT, OFFSET"),
            Map.entry("exposition/infrastructure/persistance/depot/ExpositionDepot.java", "FILTER (WHERE"),
            Map.entry("mortalite/infrastructure/persistance/sql/DecesSql.java", "LIMIT"),
            Map.entry("notification/infrastructure/persistance/depot/NotificationDepot.java", "LIMIT"),
            Map.entry("retention/infrastructure/persistance/sql/ArchiveSql.java", "LIMIT, OFFSET, transtypage ::"),
            Map.entry("transmission/infrastructure/persistance/depot/TransmissionDepot.java", "LIMIT"));

    /** Adaptateurs encore écrits avec {@code JdbcClient} (modules livrés avant l'ADR 0009), à migrer vers Spring Data JPA. */
    static final Set<String> JDBC_CLIENT = Set.of(
            "evenement/infrastructure/persistance/adaptateur/MesureEvenementsAdaptateur.java",
            "exposition/infrastructure/persistance/adaptateur/VentilationInterventionsAdaptateur.java",
            "mortalite/infrastructure/persistance/adaptateur/RegistreDecesAdaptateur.java",
            "retention/infrastructure/persistance/adaptateur/ArchiveLectureAdaptateur.java");

    private DettePortabiliteSgbd() {
    }
}
