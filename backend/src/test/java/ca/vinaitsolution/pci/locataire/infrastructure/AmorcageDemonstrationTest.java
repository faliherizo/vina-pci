package ca.vinaitsolution.pci.locataire.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import ca.vinaitsolution.pci.commun.application.port.RattachementIdentite;
import ca.vinaitsolution.pci.commun.application.vue.IdentiteExterneVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.domaine.entite.FournisseurIdentite;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.adaptateur.FournisseurIdentiteAdaptateur;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.testcontainers.containers.Container.ExecResult;
import org.testcontainers.utility.MountableFile;

/**
 * Amorçage de la démonstration OVH (ST-64, ADR 0058) contre le schéma réel : le script écrit hors de l'application, il doit produire
 * ce que les modules savent relire — un fournisseur qui respecte les invariantes du domaine (MT-12, règle 6) et un rattachement
 * résolu — et rester idempotent.
 */
class AmorcageDemonstrationTest extends IntegrationPostgres {

    private static final Path SCRIPT = Path.of("..", "deploiement", "ovh", "amorcage", "demonstration.sql");
    private static final String DANS_LE_CONTENEUR = "/tmp/demonstration.sql";
    private static final LocataireId DEMO = new LocataireId(UUID.fromString("0f3c2b1a-0000-4000-8000-00000000d3a0"));
    private static final String DOMAINE = "pci.exemple.ca";
    private static final String EMETTEUR = "https://" + DOMAINE + "/oidc/realms/pci-demo";
    private static final UUID UTILISATEUR = UUID.fromString("0f3c2b1a-0000-4000-8000-0000000064b0");
    private static final String SUJET_KEYCLOAK = "5c1f0e10-0000-4000-8000-0000000064a3";

    @Autowired
    private FournisseurIdentiteAdaptateur fournisseurs;

    @Autowired
    private RattachementIdentite rattachement;

    /**
     * Ce que le contexte Liquibase « demo » fournit au palier OVH, et dont le script dépend : le tenant, son administrateur et les
     * utilisateurs des profils métier (ST-67) et du comité d'évaluation de l'appel d'offres. Après
     * les migrations (contexte Spring démarré), et idempotent.
     */
    @BeforeEach
    void tenantDeDemonstration() {
        proprietaire().sql("INSERT INTO locataire.locataire (locataire_id, code, nom, langues_actives, fuseau_horaire, "
                + "administrateur_initial) VALUES (:id, 'demo', 'Démonstration', 'fr-CA', 'America/Toronto', 'developpeur-local') "
                + "ON CONFLICT DO NOTHING").param("id", DEMO.valeur()).update();
        proprietaire().sql("INSERT INTO identite.utilisateur (locataire_id, id, sujet, nom_affiche, est_actif) "
                + "VALUES (:id, :utilisateur, 'developpeur-local', 'Développeur local', true) ON CONFLICT DO NOTHING")
                .param("id", DEMO.valeur()).param("utilisateur", UTILISATEUR).update();
        proprietaire().sql("INSERT INTO identite.utilisateur (locataire_id, id, sujet, nom_affiche, est_actif) "
                + "SELECT :id, md5(:id || p.sujet)::uuid, p.sujet, p.sujet, true FROM unnest(CAST(:sujets AS text[])) AS p(sujet) "
                + "ON CONFLICT DO NOTHING").param("id", DEMO.valeur())
                .param("sujets", new String[] {"conseillere-demo", "gestionnaire-demo", "pilote-demo", "microbiologiste-demo",
                    "superutilisateur-demo", "ti-demo", "evaluation-a-demo", "evaluation-b-demo", "evaluation-c-demo"}).update();
        POSTGRES.copyFileToContainer(MountableFile.forHostPath(SCRIPT), DANS_LE_CONTENEUR);
    }

    private static ExecResult amorcer() throws IOException, InterruptedException {
        return POSTGRES.execInContainer("psql", "-q", "-X", "-v", "ON_ERROR_STOP=1", "-U", POSTGRES.getUsername(),
                "-d", POSTGRES.getDatabaseName(), "-v", "domaine=" + DOMAINE, "-f", DANS_LE_CONTENEUR);
    }

    @Test
    void doitInscrireUnFournisseurQueLeDomaineAdmetEtRattacherLeCompte() throws Exception {
        // Act
        ExecResult resultat = amorcer();

        // Assert
        assertThat(resultat.getExitCode()).as(resultat.getStderr()).isZero();
        Optional<FournisseurIdentite> fournisseur = fournisseurs.charger(DEMO);
        assertThat(fournisseur).get().satisfies(inscrit -> {
            assertThat(inscrit.adresses().emetteur()).isEqualTo(EMETTEUR);
            assertThat(inscrit.reglage().revendication().valeur()).isEqualTo("sub");
        });
        assertThat(rattachement.sujet(DEMO, new IdentiteExterneVue(EMETTEUR, SUJET_KEYCLOAK))).contains("developpeur-local");
    }

    @Test
    void doitPouvoirEtreRejoueSansErreurNiDoublon() throws Exception {
        // Arrange
        amorcer();

        // Act
        ExecResult resultat = amorcer();

        // Assert
        assertThat(resultat.getExitCode()).as(resultat.getStderr()).isZero();
        assertThat(proprietaire().sql("SELECT count(*) FROM identite.identite_externe WHERE locataire_id = :id AND emetteur = :emetteur")
                .param("id", DEMO.valeur()).param("emetteur", EMETTEUR).query(Long.class).single()).isEqualTo(10L);
    }

    @ParameterizedTest
    @CsvSource({"5c1f0e10-0000-4000-8000-0000000067c1, conseillere-demo", "5c1f0e10-0000-4000-8000-0000000067c2, gestionnaire-demo",
        "5c1f0e10-0000-4000-8000-0000000067c3, pilote-demo", "5c1f0e10-0000-4000-8000-0000000067c4, microbiologiste-demo",
        "5c1f0e10-0000-4000-8000-0000000067c5, superutilisateur-demo", "5c1f0e10-0000-4000-8000-0000000067c6, ti-demo",
        "5c1f0e10-0000-4000-8000-0000000067d1, evaluation-a-demo", "5c1f0e10-0000-4000-8000-0000000067d2, evaluation-b-demo",
        "5c1f0e10-0000-4000-8000-0000000067d3, evaluation-c-demo"})
    void doitRattacherLeCompteDeChaqueProfilMetierASonUtilisateur(String sub, String sujet) throws Exception {
        // Arrange
        amorcer();

        // Act
        Optional<String> rattache = rattachement.sujet(DEMO, new IdentiteExterneVue(EMETTEUR, sub));

        // Assert
        assertThat(rattache).contains(sujet);
    }
}
