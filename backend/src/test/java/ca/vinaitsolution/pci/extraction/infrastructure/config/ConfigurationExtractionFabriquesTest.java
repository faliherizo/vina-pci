package ca.vinaitsolution.pci.extraction.infrastructure.config;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.TransactionDuTenant;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.CreerCompteOdbcGestionnaire;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.EmettreCleExtractionGestionnaire;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.RattacherIdentiteEntraGestionnaire;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.RenouvelerCompteOdbcGestionnaire;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.RevoquerCleExtractionGestionnaire;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.RevoquerCompteOdbcGestionnaire;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.VerifierCleExtractionGestionnaire;
import ca.vinaitsolution.pci.extraction.application.port.ClesExtractionLecture;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbc;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbcLecture;
import ca.vinaitsolution.pci.extraction.application.port.GenerateurCompteOdbc;
import ca.vinaitsolution.pci.extraction.application.port.GenerateurSecret;
import ca.vinaitsolution.pci.extraction.application.port.IdentitesEntraOdbc;
import ca.vinaitsolution.pci.extraction.application.requete.gestionnaire.ListerClesExtractionGestionnaire;
import ca.vinaitsolution.pci.extraction.application.requete.gestionnaire.ListerComptesOdbcGestionnaire;
import ca.vinaitsolution.pci.extraction.domaine.port.CleExtractionRepository;
import ca.vinaitsolution.pci.extraction.domaine.valeur.ModeCompteOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.ModesComptesOdbc;
import ca.vinaitsolution.pci.extraction.infrastructure.odbc.RemiseEnClair;
import ca.vinaitsolution.pci.extraction.infrastructure.odbc.RemiseScram;
import ca.vinaitsolution.pci.extraction.infrastructure.odbc.adaptateur.GenerateurCompteOdbcAdaptateur;
import ca.vinaitsolution.pci.extraction.infrastructure.persistance.adaptateur.IdentitesEntraAdaptateur;
import ca.vinaitsolution.pci.extraction.infrastructure.persistance.adaptateur.IdentitesEntraIndisponiblesAdaptateur;
import ca.vinaitsolution.pci.extraction.infrastructure.proprietes.ProprietesOdbc;
import ca.vinaitsolution.pci.extraction.infrastructure.secret.adaptateur.GenerateurSecretAdaptateur;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * Chaque fabrique de la configuration rend le composant attendu (ADR 0070) : un contexte Spring en cache ne rappelle pas les
 * méthodes {@code @Bean}, ce test les appelle donc directement.
 */
class ConfigurationExtractionFabriquesTest {

    private static final ConfigurationExtraction CONFIGURATION = new ConfigurationExtraction();
    private static final CleExtractionRepository CLES = mock(CleExtractionRepository.class);
    private static final GenerateurSecret SECRETS = mock(GenerateurSecret.class);
    private static final Horloge HORLOGE = mock(Horloge.class);
    private static final ComptesOdbc COMPTES = mock(ComptesOdbc.class);
    private static final ComptesOdbcLecture LECTURE = mock(ComptesOdbcLecture.class);
    private static final GenerateurCompteOdbc GENERATEUR = mock(GenerateurCompteOdbc.class);
    private static final ModesComptesOdbc MODES = new ProprietesOdbc("bd.exemple.local", 1433, "pci", List.of()).modesOfferts();
    private static final ProprietesOdbc PROPRIETES = new ProprietesOdbc("bd.exemple.local", 1433, "pci",
            List.of(ModeCompteOdbc.MOT_DE_PASSE));

    static Stream<Arguments> fabriques() {
        return Stream.of(
                fabrique(() -> CONFIGURATION.emettreCleExtractionGestionnaire(CLES, SECRETS, mock(GenerateurIdentifiant.class), HORLOGE),
                        EmettreCleExtractionGestionnaire.class),
                fabrique(() -> CONFIGURATION.revoquerCleExtractionGestionnaire(CLES, HORLOGE), RevoquerCleExtractionGestionnaire.class),
                fabrique(() -> CONFIGURATION.verifierCleExtractionGestionnaire(CLES, SECRETS, HORLOGE), VerifierCleExtractionGestionnaire.class),
                fabrique(CONFIGURATION::generateurSecret, GenerateurSecretAdaptateur.class),
                fabrique(() -> CONFIGURATION.listerClesExtractionGestionnaire(mock(ClesExtractionLecture.class), HORLOGE),
                        ListerClesExtractionGestionnaire.class),
                fabrique(CONFIGURATION::remiseScram, RemiseScram.class),
                fabrique(CONFIGURATION::remiseEnClair, RemiseEnClair.class),
                fabrique(CONFIGURATION::identitesEntraIndisponibles, IdentitesEntraIndisponiblesAdaptateur.class),
                fabrique(() -> CONFIGURATION.identitesEntra(mock(EntityManager.class), mock(TransactionDuTenant.class)),
                        IdentitesEntraAdaptateur.class),
                fabrique(() -> CONFIGURATION.rattacherIdentiteEntraGestionnaire(mock(IdentitesEntraOdbc.class), LECTURE, MODES),
                        RattacherIdentiteEntraGestionnaire.class),
                fabrique(CONFIGURATION::generateurCompteOdbc, GenerateurCompteOdbcAdaptateur.class),
                fabrique(() -> CONFIGURATION.creerCompteOdbcGestionnaire(COMPTES, LECTURE, GENERATEUR, MODES), CreerCompteOdbcGestionnaire.class),
                fabrique(() -> CONFIGURATION.renouvelerCompteOdbcGestionnaire(COMPTES, LECTURE, GENERATEUR),
                        RenouvelerCompteOdbcGestionnaire.class),
                fabrique(() -> CONFIGURATION.revoquerCompteOdbcGestionnaire(COMPTES, LECTURE), RevoquerCompteOdbcGestionnaire.class),
                fabrique(() -> CONFIGURATION.listerComptesOdbcGestionnaire(LECTURE, PROPRIETES, MODES), ListerComptesOdbcGestionnaire.class));
    }

    private static Arguments fabrique(Supplier<Object> fabrique, Class<?> attendu) {
        return Arguments.of(fabrique, attendu);
    }

    @ParameterizedTest
    @MethodSource("fabriques")
    void doitRendreLeComposantAttenduDeChaqueFabrique(Supplier<Object> fabrique, Class<?> attendu) {
        // Act
        Object composant = fabrique.get();

        // Assert
        assertThat(composant).isInstanceOf(attendu);
    }
}
