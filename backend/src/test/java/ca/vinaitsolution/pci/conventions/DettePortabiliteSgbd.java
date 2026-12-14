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
            Map.entry("parcours/infrastructure/persistance/depot/SejourDepot.java", "LIMIT"),
            Map.entry("parcours/infrastructure/persistance/sql/CoPresencesSql.java", "LIMIT, transtypage ::"),
            Map.entry("parcours/infrastructure/persistance/sql/ReadmissionsSql.java", "LIMIT, OFFSET, make_interval"),
            Map.entry("parcours/infrastructure/persistance/sql/SejoursInstallationSql.java", "EXTRACT(EPOCH, LIMIT, OFFSET"),
            Map.entry("patient/infrastructure/persistance/sql/DonneesDeclarationSql.java", "LIMIT"),
            Map.entry("patient/infrastructure/persistance/sql/PatientLectureSql.java", "LIMIT, OFFSET"),
            Map.entry("retention/infrastructure/persistance/sql/ArchiveSql.java", "LIMIT, OFFSET, transtypage ::"),
            Map.entry("surveillance/infrastructure/persistance/sql/DiagnosticsPatientsSql.java", "LIMIT"),
            Map.entry("surveillance/infrastructure/persistance/sql/StatistiquesCasSql.java", "LIMIT"),
            Map.entry("transmission/infrastructure/persistance/depot/TransmissionDepot.java", "LIMIT"));

    /** Adaptateurs encore écrits avec {@code JdbcClient} (modules livrés avant l'ADR 0009), à migrer vers Spring Data JPA. */
    static final Set<String> JDBC_CLIENT = Set.of(
            "evenement/infrastructure/persistance/adaptateur/MesureEvenementsAdaptateur.java",
            "exposition/infrastructure/persistance/adaptateur/VentilationInterventionsAdaptateur.java",
            "mortalite/infrastructure/persistance/adaptateur/RegistreDecesAdaptateur.java",
            "parcours/infrastructure/persistance/adaptateur/CoPresencesAdaptateur.java",
            "parcours/infrastructure/persistance/adaptateur/MesureReadmissionsAdaptateur.java",
            "parcours/infrastructure/persistance/adaptateur/SejourLectureAdaptateur.java",
            "parcours/infrastructure/persistance/adaptateur/VentilationSejoursAdaptateur.java",
            "patient/infrastructure/persistance/adaptateur/IdentifiantProtegeLectureAdaptateur.java",
            "patient/infrastructure/persistance/adaptateur/IdentitesPatientsAdaptateur.java",
            "patient/infrastructure/persistance/adaptateur/PatientLectureAdaptateur.java",
            "patient/infrastructure/persistance/adaptateur/PatientRepositoryAdaptateur.java",
            "patient/infrastructure/publication/adaptateur/DonneesDeclarationPatientAdaptateur.java",
            "patient/infrastructure/publication/adaptateur/IdentifiantsEnClairAdaptateur.java",
            "retention/infrastructure/persistance/adaptateur/ArchiveLectureAdaptateur.java",
            "surveillance/infrastructure/persistance/adaptateur/DiagnosticsPatientsAdaptateur.java",
            "surveillance/infrastructure/persistance/adaptateur/StatistiquesCasAdaptateur.java");

    private DettePortabiliteSgbd() {
    }
}
