package ca.vinaitsolution.pci.identite.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import ca.vinaitsolution.pci.commun.application.port.ResolutionPermissions;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.identite.application.port.PermissionsConnues;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.core.io.ClassPathResource;
import org.testcontainers.containers.Container.ExecResult;
import org.testcontainers.images.builder.Transferable;

/**
 * Profils métier de démonstration (ST-67) et rôle du détenteur de l'information (ST-75, réponse E-144) : les changesets du contexte
 * « demo », exécutés tels quels contre le schéma réel, doivent donner à chaque compte fictif exactement les droits de son profil,
 * résolus comme à chaque requête (MT-07), et tous connus du code.
 */
class ProfilsDemonstrationTest extends IntegrationPostgres {

    private static final Path DEMO = Path.of("src", "main", "resources", "db", "changelog", "identite", "demo.sql");
    private static final Pattern CHANGESET = Pattern.compile(
            "(?s)--changeset pci:identite:demo-03[0-2]-(?:profils-metier|detenteur-information|saisie-si-spin).*?(?=\\n--changeset|\\z)");
    private static final String DANS_LE_CONTENEUR = "/tmp/profils-metier.sql";
    private static final LocataireId TENANT = new LocataireId(UUID.fromString("0f3c2b1a-0000-4000-8000-00000000d3a0"));
    private static final List<String> SUJETS = List.of("conseillere-demo", "gestionnaire-demo", "pilote-demo", "microbiologiste-demo",
            "superutilisateur-demo", "ti-demo");
    private static final List<String> ROLES = List.of("conseillere-pci", "gestionnaire-pci", "pilote-applicatif", "microbiologiste",
            "super-utilisateur", "technicien-ti", "detenteur-information");
    private static final String PERMISSIONS_DES_PROFILS = "SELECT DISTINCT p.permission FROM identite.permission_role p "
            + "JOIN identite.attribution a ON a.locataire_id = p.locataire_id AND a.role_id = p.role_id "
            + "JOIN identite.utilisateur u ON u.locataire_id = a.locataire_id AND u.id = a.utilisateur_id "
            + "WHERE u.locataire_id = :tenant AND u.sujet IN (:sujets)";
    private static final String UTILISATEURS_DES_PROFILS = "(SELECT id FROM identite.utilisateur WHERE locataire_id = :tenant "
            + "AND sujet IN (:sujets))";

    /** Conseillère PCI : R sur « Valider un cas » et « Définir règles PCI » ; aucune approbation, aucune administration des accès. */
    private static final Set<String> CONSEILLERE = Set.of("patient.lire", "patient.creer", "patient.identifiant.demasquer",
            "parcours.lire", "laboratoire.lire", "surveillance.lire", "surveillance.declarer", "surveillance.valider",
            "surveillance.administrer", "precaution.lire", "precaution.gerer", "alerte.lire", "alerte.accuser", "alerte.gerer",
            "eclosion.lire", "eclosion.gerer", "exposition.lire", "exposition.gerer", "evenement.lire", "evenement.saisir",
            "mortalite.lire", "mortalite.declarer", "analytique.lire", "referentiel.lire", "organisation.lire", "transmission.saisir");
    private static final Set<String> GESTIONNAIRE = union(CONSEILLERE, "surveillance.approuver", "alerte.administrer",
            "precaution.administrer", "eclosion.administrer", "exposition.administrer", "analytique.administrer",
            "analytique.exporter-nominatif", "analytique.ventiler-medecin", "audit.consultations.lire", "identite.lire",
            "audit.configuration.lire");
    /** Détenteur de l'information (E-144) : les deux journaux, et rien d'autre. */
    private static final Set<String> DETENTEUR = Set.of("audit.configuration.lire", "audit.consultations.lire");
    private static final Set<String> SUPER_UTILISATEUR = union(CONSEILLERE, "identite.lire");
    private static final Set<String> PILOTE = Set.of("referentiel.lire", "referentiel.administrer", "organisation.lire",
            "organisation.administrer", "identite.lire", "identite.administrer", "configuration.administrer",
            "configuration.formulaire.publier", "notification.administrer", "laboratoire.administrer", "evenement.administrer",
            "integration.lire", "audit.configuration.lire");
    private static final Set<String> MICROBIOLOGISTE = Set.of("patient.lire", "parcours.lire", "laboratoire.lire", "surveillance.lire",
            "precaution.lire", "alerte.lire", "eclosion.lire", "exposition.lire", "analytique.lire", "referentiel.lire",
            "organisation.lire");
    private static final Set<String> TECHNICIEN = Set.of("integration.lire", "integration.administrer", "transmission.administrer",
            "securite.evenements.gerer", "audit.configuration.lire", "organisation.lire", "referentiel.lire");
    /** Permissions qui ouvrent une donnée de patient (routes `/patients/**`, cas, portages, événements, décès, exports nominatifs). */
    private static final Set<String> DONNEES_DE_PATIENT = Set.of("patient.lire", "patient.creer", "patient.identifiant.demasquer",
            "parcours.lire", "laboratoire.lire", "surveillance.lire", "precaution.lire", "alerte.lire", "eclosion.lire",
            "exposition.lire", "evenement.lire", "mortalite.lire", "analytique.lire", "analytique.exporter-nominatif",
            "audit.consultations.lire", "portabilite.exporter", "extraction.utiliser", "retention.archives.lire");

    @Autowired
    private ResolutionPermissions resolution;

    @Autowired
    private PermissionsConnues connues;

    private static Set<String> union(Set<String> base, String... ajouts) {
        return Stream.concat(base.stream(), Stream.of(ajouts)).collect(Collectors.toUnmodifiableSet());
    }

    /**
     * Le changeset, sans ses lignes de retour arrière, rejoué avant chaque essai après la purge de ses seules lignes et de ce qui les
     * référence (rattachements de l'amorçage OVH, invitations) : indépendant de l'ordre des classes sur la base partagée.
     */
    @BeforeEach
    void profilsMetier() throws IOException, InterruptedException {
        purger("DELETE FROM identite.identite_externe WHERE locataire_id = :tenant AND utilisateur_id IN " + UTILISATEURS_DES_PROFILS);
        purger("DELETE FROM identite.invitation WHERE locataire_id = :tenant AND utilisateur_id IN " + UTILISATEURS_DES_PROFILS);
        purger("DELETE FROM identite.attribution WHERE locataire_id = :tenant AND utilisateur_id IN " + UTILISATEURS_DES_PROFILS);
        purger("DELETE FROM identite.utilisateur WHERE locataire_id = :tenant AND sujet IN (:sujets)");
        purger("DELETE FROM identite.permission_role WHERE locataire_id = :tenant AND role_id IN "
                + "(SELECT id FROM identite.role WHERE locataire_id = :tenant AND code IN (:roles))");
        purger("DELETE FROM identite.role WHERE locataire_id = :tenant AND code IN (:roles)");
        purger("DELETE FROM identite.permission_role WHERE permission = 'transmission.saisir'");
        List<String> changesets = CHANGESET.matcher(Files.readString(DEMO, StandardCharsets.UTF_8)).results()
                .map(MatchResult::group).toList();
        Optional.of(changesets).filter(trouves -> trouves.size() == 3)
                .orElseThrow(() -> new IllegalStateException("Changesets demo-030 à demo-032 introuvables dans " + DEMO));
        String script = changesets.stream().flatMap(String::lines).filter(ligne -> !ligne.startsWith("--rollback"))
                .collect(Collectors.joining("\n"));
        POSTGRES.copyFileToContainer(Transferable.of(script), DANS_LE_CONTENEUR);
        ExecResult resultat = POSTGRES.execInContainer("psql", "-q", "-X", "-v", "ON_ERROR_STOP=1", "-U", POSTGRES.getUsername(),
                "-d", POSTGRES.getDatabaseName(), "-f", DANS_LE_CONTENEUR);
        Optional.of(resultat).filter(joue -> joue.getExitCode() == 0)
                .orElseThrow(() -> new IllegalStateException("Changesets demo-030 à demo-032 en échec : " + resultat.getStderr()));
    }

    private void purger(String sql) {
        proprietaire().sql(sql).param("tenant", TENANT.valeur()).param("sujets", SUJETS).param("roles", ROLES).update();
    }

    private Set<String> permissions(String sujet) {
        return resolution.permissions(TENANT, sujet).toutesPortees();
    }

    @Test
    void doitNAccorderAuxProfilsQueDesPermissionsConnuesDuCode() {
        // Act
        List<String> accordees = proprietaire().sql(PERMISSIONS_DES_PROFILS).param("tenant", TENANT.valeur()).param("sujets", SUJETS)
                .query(String.class).list();

        // Assert
        assertThat(accordees).isNotEmpty();
        assertThat(connues.connues()).containsAll(accordees);
    }

    @Test
    void doitResoudreExactementLesDroitsDeLaConseillere() {
        // Act
        Set<String> conseillere = permissions("conseillere-demo");

        // Assert
        assertThat(conseillere).containsExactlyInAnyOrderElementsOf(CONSEILLERE);
    }

    @Test
    void doitResoudreExactementLesDroitsDeLaGestionnaire() {
        // Act
        Set<String> gestionnaire = permissions("gestionnaire-demo");

        // Assert
        assertThat(gestionnaire).containsExactlyInAnyOrderElementsOf(GESTIONNAIRE).doesNotContain("identite.administrer");
    }

    @Test
    void doitResoudreExactementLesDroitsDuSuperUtilisateur() {
        // Act
        Set<String> superUtilisateur = permissions("superutilisateur-demo");

        // Assert
        assertThat(superUtilisateur).containsExactlyInAnyOrderElementsOf(SUPER_UTILISATEUR);
    }

    @Test
    void doitResoudreExactementLesDroitsDuMicrobiologisteSansAucuneEcriture() {
        // Act
        Set<String> microbiologiste = permissions("microbiologiste-demo");

        // Assert
        assertThat(microbiologiste).containsExactlyInAnyOrderElementsOf(MICROBIOLOGISTE)
                .allMatch(permission -> permission.endsWith(".lire"));
    }

    @Test
    void doitResoudreExactementLesDroitsDuPiloteSansAucuneDonneeDePatient() {
        // Act
        Set<String> pilote = permissions("pilote-demo");

        // Assert
        assertThat(pilote).containsExactlyInAnyOrderElementsOf(PILOTE).doesNotContainAnyElementsOf(DONNEES_DE_PATIENT);
    }

    @Test
    void doitResoudreExactementLesDroitsDuTechnicienSansAucuneDonneeDePatient() {
        // Act
        Set<String> technicien = permissions("ti-demo");

        // Assert
        assertThat(technicien).containsExactlyInAnyOrderElementsOf(TECHNICIEN).doesNotContainAnyElementsOf(DONNEES_DE_PATIENT);
    }

    @Test
    void doitReserverLApprobationDesDefinitionsALaGestionnaire() {
        // Act
        List<String> approbateurs = proprietaire().sql("SELECT u.sujet FROM identite.utilisateur u JOIN identite.attribution a "
                + "ON a.locataire_id = u.locataire_id AND a.utilisateur_id = u.id JOIN identite.permission_role p "
                + "ON p.locataire_id = a.locataire_id AND p.role_id = a.role_id WHERE u.locataire_id = :tenant "
                + "AND p.permission = 'surveillance.approuver' AND u.sujet IN (:sujets)").param("tenant", TENANT.valeur())
                .param("sujets", SUJETS).query(String.class).list();

        // Assert
        assertThat(approbateurs).containsExactly("gestionnaire-demo");
    }

    @Test
    void doitLimiterLeRoleDuDetenteurDeLInformationAuxDeuxJournaux() {
        // Act
        List<String> accordees = proprietaire().sql("SELECT p.permission FROM identite.permission_role p JOIN identite.role r "
                + "ON r.locataire_id = p.locataire_id AND r.id = p.role_id WHERE r.locataire_id = :tenant "
                + "AND r.code = 'detenteur-information'").param("tenant", TENANT.valeur()).query(String.class).list();

        // Assert
        assertThat(accordees).containsExactlyInAnyOrderElementsOf(DETENTEUR).doesNotContain("patient.lire", "parcours.lire",
                "laboratoire.lire", "surveillance.lire", "analytique.exporter-nominatif", "extraction.utiliser");
    }

    @Test
    void doitPermettreAuPiloteEtALaGestionnaireDeLireLeJournalDAudit() {
        // Act
        List<String> lecteurs = lecteursDe("audit.configuration.lire");

        // Assert
        assertThat(lecteurs).contains("pilote-demo", "gestionnaire-demo");
    }

    @Test
    void doitReserverLeJournalDesConsultationsAuDetenteurDeLInformation() {
        // Act
        List<String> lecteurs = lecteursDe("audit.consultations.lire");

        // Assert
        assertThat(lecteurs).containsExactly("gestionnaire-demo");
    }

    private List<String> lecteursDe(String permission) {
        return proprietaire().sql("SELECT DISTINCT u.sujet FROM identite.utilisateur u JOIN identite.attribution a "
                + "ON a.locataire_id = u.locataire_id AND a.utilisateur_id = u.id JOIN identite.permission_role p "
                + "ON p.locataire_id = a.locataire_id AND p.role_id = a.role_id WHERE u.locataire_id = :tenant "
                + "AND p.permission = :permission AND u.sujet IN (:sujets)").param("tenant", TENANT.valeur())
                .param("permission", permission).param("sujets", SUJETS).query(String.class).list();
    }

    @Test
    void doitRefuserLaReceptionDesInterfacesATousLesProfils() {
        // Act
        List<String> accordees = proprietaire().sql(PERMISSIONS_DES_PROFILS).param("tenant", TENANT.valeur()).param("sujets", SUJETS)
                .query(String.class).list();

        // Assert
        assertThat(accordees).doesNotContain("integration.recevoir", "integration.migrer", "patient.fusion.defaire");
    }

    @Test
    void doitProposerChaqueProfilALaConnexionLocaleAvecSesLibellesFrancaisEtAnglais() {
        // Arrange
        YamlPropertiesFactoryBean yaml = new YamlPropertiesFactoryBean();
        yaml.setResources(new ClassPathResource("application-local.yml"));
        Properties local = yaml.getObject();

        // Act
        List<String> libelles = IntStream.range(0, 50)
                .filter(rang -> SUJETS.contains(local.getProperty("pci.developpement.connexion.profils[" + rang + "].sujet", "")))
                .mapToObj(rang -> "pci.developpement.connexion.profils[" + rang + "].libelles.")
                .flatMap(prefixe -> Stream.of(local.getProperty(prefixe + "fr-CA"), local.getProperty(prefixe + "en-CA")))
                .toList();

        // Assert
        assertThat(libelles).hasSize(2 * SUJETS.size()).doesNotContainNull().allMatch(libelle -> !libelle.isBlank())
                .doesNotHaveDuplicates();
    }
}
