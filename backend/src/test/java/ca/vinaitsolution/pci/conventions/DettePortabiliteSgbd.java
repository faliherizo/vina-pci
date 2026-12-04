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
            Map.entry("alerte/infrastructure/persistance/depot/ParametresAlerteDepot.java", "ON CONFLICT"),
            Map.entry("audit/infrastructure/isolement/adaptateur/InspectionIsolementAdaptateur.java", "LIMIT"),
            Map.entry("audit/infrastructure/persistance/depot/TeteJournalConfigurationDepot.java", "ON CONFLICT"),
            Map.entry("audit/infrastructure/persistance/sql/ConsultationSensibleSql.java", "LIMIT, OFFSET"),
            Map.entry("audit/infrastructure/persistance/sql/JournalConfigurationSql.java", "LIMIT, OFFSET, transtypage ::"),
            Map.entry("configuration/infrastructure/persistance/depot/TableauDeBordDepot.java", "ON CONFLICT"),
            Map.entry("eclosion/infrastructure/persistance/depot/ParametresEclosionDepot.java", "ON CONFLICT"),
            Map.entry("evenement/infrastructure/persistance/depot/AlertesComplicationDepot.java", "ON CONFLICT"),
            Map.entry("evenement/infrastructure/persistance/sql/RapportEvenementsSql.java", "LIMIT, OFFSET"),
            Map.entry("exposition/infrastructure/persistance/depot/ExpositionDepot.java", "FILTER (WHERE"),
            Map.entry("exposition/infrastructure/persistance/depot/ParametresExpositionDepot.java", "ON CONFLICT"),
            Map.entry("incident/infrastructure/persistance/depot/SeuilsDetectionDepot.java", "ON CONFLICT"),
            Map.entry("laboratoire/infrastructure/persistance/depot/ParametresLaboratoireDepot.java", "ON CONFLICT"),
            Map.entry("locataire/infrastructure/persistance/sql/LocataireSql.java", "LIMIT, OFFSET, jsonb, transtypage ::"),
            Map.entry("mortalite/infrastructure/persistance/sql/DecesSql.java", "LIMIT"),
            Map.entry("notification/infrastructure/persistance/depot/DestinatairesDepot.java", "ON CONFLICT"),
            Map.entry("notification/infrastructure/persistance/depot/NotificationDepot.java", "LIMIT"),
            Map.entry("organisation/infrastructure/persistance/sql/OrganisationSql.java", "LIMIT, ON CONFLICT"),
            Map.entry("parcours/infrastructure/persistance/depot/SejourDepot.java", "LIMIT"),
            Map.entry("parcours/infrastructure/persistance/sql/CoPresencesSql.java", "LIMIT, transtypage ::"),
            Map.entry("parcours/infrastructure/persistance/sql/ReadmissionsSql.java", "LIMIT, OFFSET, make_interval"),
            Map.entry("parcours/infrastructure/persistance/sql/SejoursInstallationSql.java", "EXTRACT(EPOCH, LIMIT, OFFSET"),
            Map.entry("patient/infrastructure/persistance/sql/DonneesDeclarationSql.java", "LIMIT"),
            Map.entry("patient/infrastructure/persistance/sql/PatientLectureSql.java", "LIMIT, OFFSET"),
            Map.entry("precaution/infrastructure/persistance/depot/ParametresPrecautionDepot.java", "ON CONFLICT"),
            Map.entry("referentiel/infrastructure/persistance/sql/CatalogueSql.java", "LIMIT, OFFSET, jsonb"),
            Map.entry("referentiel/infrastructure/persistance/sql/TypeIdentifiantSql.java", "LIMIT, jsonb"),
            Map.entry("retention/infrastructure/persistance/depot/DureesRetentionDepot.java", "ON CONFLICT"),
            Map.entry("retention/infrastructure/persistance/sql/ArchiveSql.java", "LIMIT, OFFSET, transtypage ::"),
            Map.entry("surveillance/infrastructure/persistance/depot/ParametresSurveillanceDepot.java", "ON CONFLICT"),
            Map.entry("surveillance/infrastructure/persistance/sql/DiagnosticsPatientsSql.java", "LIMIT"),
            Map.entry("surveillance/infrastructure/persistance/sql/StatistiquesCasSql.java", "LIMIT"),
            Map.entry("transmission/infrastructure/persistance/depot/DesignationDepot.java", "ON CONFLICT"),
            Map.entry("transmission/infrastructure/persistance/depot/TransmissionDepot.java", "LIMIT"));

    /** Adaptateurs encore écrits avec {@code JdbcClient} (modules livrés avant l'ADR 0009), à migrer vers Spring Data JPA. */
    static final Set<String> JDBC_CLIENT = Set.of(
            "audit/infrastructure/isolement/adaptateur/InspectionIsolementAdaptateur.java",
            "audit/infrastructure/persistance/adaptateur/ConsultationLectureAdaptateur.java",
            "audit/infrastructure/persistance/adaptateur/ConsultationSensibleRepositoryAdaptateur.java",
            "audit/infrastructure/persistance/adaptateur/JournalConfigurationLectureAdaptateur.java",
            "audit/infrastructure/publication/adaptateur/ActiviteConsultationsAdaptateur.java",
            "evenement/infrastructure/persistance/adaptateur/MesureEvenementsAdaptateur.java",
            "exposition/infrastructure/persistance/adaptateur/VentilationInterventionsAdaptateur.java",
            "locataire/infrastructure/persistance/adaptateur/DestructionRepositoryAdaptateur.java",
            "locataire/infrastructure/persistance/adaptateur/FournisseurIdentiteAdaptateur.java",
            "locataire/infrastructure/persistance/adaptateur/LocataireLectureAdaptateur.java",
            "locataire/infrastructure/persistance/adaptateur/LocataireRepositoryAdaptateur.java",
            "locataire/infrastructure/persistance/adaptateur/ModulesLocataireRepositoryAdaptateur.java",
            "locataire/infrastructure/publication/adaptateur/ModulesInactifsAdaptateur.java",
            "locataire/infrastructure/publication/adaptateur/PlafondLicencesAdaptateur.java",
            "locataire/infrastructure/publication/adaptateur/RegistreLocatairesAdaptateur.java",
            "locataire/infrastructure/publication/adaptateur/RepertoireLocatairesActifsAdaptateur.java",
            "mortalite/infrastructure/persistance/adaptateur/RegistreDecesAdaptateur.java",
            "organisation/infrastructure/persistance/adaptateur/InstallationLectureAdaptateur.java",
            "organisation/infrastructure/persistance/adaptateur/InstallationRepositoryAdaptateur.java",
            "organisation/infrastructure/persistance/adaptateur/ParametresOrganisationRepositoryAdaptateur.java",
            "organisation/infrastructure/persistance/adaptateur/UniteRepositoryAdaptateur.java",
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
            "referentiel/infrastructure/persistance/adaptateur/CatalogueLectureAdaptateur.java",
            "referentiel/infrastructure/persistance/adaptateur/CatalogueRepositoryAdaptateur.java",
            "referentiel/infrastructure/persistance/adaptateur/CorrespondanceRepositoryAdaptateur.java",
            "referentiel/infrastructure/persistance/adaptateur/TypeIdentifiantLectureAdaptateur.java",
            "referentiel/infrastructure/persistance/adaptateur/TypeIdentifiantRepositoryAdaptateur.java",
            "referentiel/infrastructure/persistance/adaptateur/ValeurCatalogueRepositoryAdaptateur.java",
            "retention/infrastructure/persistance/adaptateur/ArchiveLectureAdaptateur.java",
            "surveillance/infrastructure/persistance/adaptateur/DiagnosticsPatientsAdaptateur.java",
            "surveillance/infrastructure/persistance/adaptateur/StatistiquesCasAdaptateur.java");

    private DettePortabiliteSgbd() {
    }
}
