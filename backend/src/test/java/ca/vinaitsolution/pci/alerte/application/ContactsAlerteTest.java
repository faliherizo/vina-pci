package ca.vinaitsolution.pci.alerte.application;

import ca.vinaitsolution.pci.alerte.application.commande.MettreContactsSousSuiviCommande;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.DeclarerPortageGestionnaire;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.MettreContactsSousSuiviGestionnaire;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.ValeursAlerteGestionnaire;
import ca.vinaitsolution.pci.alerte.application.requete.RechercherContactsRequete;
import ca.vinaitsolution.pci.alerte.application.requete.gestionnaire.RechercherContactsGestionnaire;
import ca.vinaitsolution.pci.alerte.application.vue.ContactVue;
import ca.vinaitsolution.pci.alerte.application.vue.SaisiePortageVue;
import ca.vinaitsolution.pci.alerte.domaine.entite.ParametresAlerte;
import ca.vinaitsolution.pci.alerte.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.alerte.doublure.AlerteMemoire;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.port.CoPresences;
import ca.vinaitsolution.pci.parcours.application.vue.CoPresenceVue;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsCasFixes;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsSurveillanceFixes;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.assertj.core.api.Assertions.tuple;

/** Recherche des contacts et mise sous suivi (ST-17 : CA-1 à CA-3 ; règles 1 à 3). */
class ContactsAlerteTest {

    private static final LocalDate AUJOURDHUI = LocalDate.parse("2026-11-02");
    private static final LocalDateTime DEBUT = LocalDateTime.parse("2026-10-20T00:00");
    private static final LocalDateTime FIN = LocalDateTime.parse("2026-11-02T00:00");
    private static final Acteur CONSEILLERE = new Acteur("conseillere-1");

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final AlerteMemoire memoire = new AlerteMemoire();
    private final VoisinsSurveillanceFixes catalogues = new VoisinsSurveillanceFixes();
    private final VoisinsCasFixes voisins = new VoisinsCasFixes();
    private final List<CoPresenceVue> presences = new ArrayList<>();
    private final AtomicReference<CoPresences.Periode> periodeTransmise = new AtomicReference<>();
    private final CoPresences coPresences = (tenant, index, periode) -> {
        periodeTransmise.set(periode);
        return presences;
    };
    private final DeclarerPortageGestionnaire declaration = new DeclarerPortageGestionnaire(memoire, memoire,
            new DeclarerPortageGestionnaire.Voisins(voisins, (tenant, cas, patient) -> false, new ValeursAlerteGestionnaire(catalogues)),
            new DeclarerPortageGestionnaire.Services(UUID::randomUUID, horloge(), evenement -> { }));
    private final RechercherContactsGestionnaire recherche = new RechercherContactsGestionnaire(coPresences, memoire, horloge());
    private final MettreContactsSousSuiviGestionnaire suivi = new MettreContactsSousSuiviGestionnaire(declaration, memoire, horloge());
    private final UUID epc = UUID.randomUUID();
    private final UUID autreAgent = UUID.randomUUID();
    private final UUID installation = UUID.randomUUID();
    private final UUID unite = UUID.randomUUID();
    private UUID index;
    private UUID voisin;
    private UUID autreVoisin;

    @BeforeEach
    void configurer() {
        index = voisins.patient();
        voisin = voisins.patient();
        autreVoisin = voisins.patient();
        UUID agents = catalogues.catalogue("agent-bmr");
        catalogues.valeur(agents, epc, true);
        catalogues.valeur(agents, autreAgent, true);
        memoire.enregistrer(new ParametresAlerte(locataire, new ParametresAlerte.Designation(Optional.of(new CatalogueRef(agents)),
                Optional.empty())));
    }

    @Test
    void doitRegrouperLesCoPresencesParContact() {
        // Arrange
        presences.add(new CoPresenceVue(voisin, installation, unite, DEBUT.plusHours(1), DEBUT.plusHours(3)));
        presences.add(new CoPresenceVue(autreVoisin, installation, unite, DEBUT.plusHours(1), DEBUT.plusHours(2)));
        presences.add(new CoPresenceVue(voisin, installation, unite, DEBUT.plusDays(1), DEBUT.plusDays(1).plusHours(1)));

        // Act
        List<ContactVue> contacts = recherche.traiter(requete(DEBUT, FIN, null));

        // Assert
        assertThat(contacts).extracting(ContactVue::patientId, ContactVue::minutes).containsExactly(
                tuple(voisin, 180L), tuple(autreVoisin, 60L));
        assertThat(contacts.getFirst().expositions()).extracting(ContactVue.ExpositionVue::installationId, ContactVue.ExpositionVue::minutes)
                .containsExactly(tuple(installation, 120L), tuple(installation, 60L));
        assertThat(periodeTransmise.get()).isEqualTo(new CoPresences.Periode(DEBUT, FIN));
    }

    @Test
    void doitAppliquerLaDureeMinimale() {
        // Arrange
        presences.add(new CoPresenceVue(voisin, installation, unite, DEBUT, DEBUT.plusMinutes(14)));

        // Act
        List<ContactVue> contacts = recherche.traiter(requete(DEBUT, FIN, 15));

        // Assert
        assertThat(contacts).isEmpty();
    }

    @Test
    void doitSignalerUnContactDejaSousSuivi() {
        // Arrange
        presences.add(new CoPresenceVue(voisin, installation, unite, DEBUT, DEBUT.plusHours(1)));
        suivi.traiter(commande(List.of(voisin)));

        // Act
        List<ContactVue> contacts = recherche.traiter(requete(DEBUT, FIN, null));

        // Assert
        assertThat(contacts).singleElement().extracting(ContactVue::estSuivi).isEqualTo(true);
    }

    @Test
    void doitRefuserUnePeriodeInverseeEtUneDureeNegative() {
        // Act
        List<ErreurChamp> erreurs = erreurs(() -> recherche.traiter(requete(FIN, DEBUT, -1)));

        // Assert
        assertThat(erreurs).containsExactly(new ErreurChamp("periode", "alerte.contacts.periode-invalide"),
                new ErreurChamp("minutesMinimales", "alerte.contacts.duree-invalide"));
    }

    static Stream<Arguments> periodesInvalides() {
        return Stream.of(Arguments.of(DEBUT, DEBUT.plusDays(90).plusMinutes(1)), Arguments.of(null, FIN), Arguments.of(DEBUT, null));
    }

    @ParameterizedTest
    @MethodSource("periodesInvalides")
    void doitRefuserUnePeriodeTropLongueOuIncomplete(LocalDateTime debut, LocalDateTime fin) {
        // Act
        List<ErreurChamp> erreurs = erreurs(() -> recherche.traiter(requete(debut, fin, null)));

        // Assert
        assertThat(erreurs).containsExactly(new ErreurChamp("periode", "alerte.contacts.periode-invalide"));
    }

    @Test
    void doitAccepterUnePeriodeDeQuatreVingtDixJours() {
        // Act
        List<ContactVue> contacts = recherche.traiter(requete(DEBUT, DEBUT.plusDays(90), 0));

        // Assert
        assertThat(contacts).isEmpty();
    }

    @Test
    void doitDeclarerUnPortagePourChaqueContactSansDoublon() {
        // Act
        int crees = suivi.traiter(commande(List.of(voisin, autreVoisin, voisin)));

        // Assert
        assertThat(crees).isEqualTo(2);
        assertThat(memoire.portages()).extracting(portage -> portage.declaration().patient().valeur()).containsExactlyInAnyOrder(voisin, autreVoisin);
        assertThat(memoire.portages()).allSatisfy(portage -> assertThat(portage.declaration().signature().auteur()).isEqualTo(CONSEILLERE));
    }

    @Test
    void doitIgnorerUnContactDejaSuiviPourLeMemeAgent() {
        // Arrange
        suivi.traiter(commande(List.of(voisin)));

        // Act
        int crees = suivi.traiter(commande(List.of(voisin, autreVoisin)));

        // Assert
        assertThat(crees).isEqualTo(1);
        assertThat(memoire.portages()).hasSize(2);
    }

    @Test
    void doitSuivreUnContactDejaSuiviPourUnAutreAgent() {
        // Arrange
        suivi.traiter(commande(List.of(voisin)));
        MettreContactsSousSuiviCommande autre = new MettreContactsSousSuiviCommande(locataire, List.of(voisin),
                new SaisiePortageVue(Optional.of(autreAgent), Optional.of(AUJOURDHUI), Optional.empty()), CONSEILLERE);

        // Act
        int crees = suivi.traiter(autre);

        // Assert
        assertThat(crees).isEqualTo(1);
    }

    @Test
    void doitAccepterDeuxCentsContacts() {
        // Act
        int crees = suivi.traiter(commande(Collections.nCopies(200, voisin)));

        // Assert
        assertThat(crees).isEqualTo(1);
    }

    @Test
    void doitLaisserLaDeclarationValiderUneSaisieSansAgent() {
        // Arrange
        MettreContactsSousSuiviCommande sansAgent = new MettreContactsSousSuiviCommande(locataire, List.of(voisin),
                new SaisiePortageVue(Optional.empty(), Optional.of(AUJOURDHUI), Optional.empty()), CONSEILLERE);

        // Act
        List<ErreurChamp> erreurs = erreurs(() -> suivi.traiter(sansAgent));

        // Assert
        assertThat(erreurs).containsExactly(new ErreurChamp("agentId", "alerte.portage.agent-requis"));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 201})
    void doitExigerDesContactsEnNombreBorne(int nombre) {
        // Arrange
        MettreContactsSousSuiviCommande commande = new MettreContactsSousSuiviCommande(locataire, Collections.nCopies(nombre, voisin),
                saisie(), CONSEILLERE);

        // Act
        List<ErreurChamp> erreurs = erreurs(() -> suivi.traiter(commande));

        // Assert
        assertThat(erreurs).containsExactly(new ErreurChamp("patients", "alerte.contacts.contacts-requis"));
    }

    @Test
    void doitTenirUneListeAbsenteDeContactsPourVide() {
        // Act
        MettreContactsSousSuiviCommande commande = new MettreContactsSousSuiviCommande(locataire, null, saisie(), CONSEILLERE);

        // Assert
        assertThat(commande.patients()).isEmpty();
    }

    private RechercherContactsRequete requete(LocalDateTime debut, LocalDateTime fin, Integer minutes) {
        return new RechercherContactsRequete(locataire, index, debut, fin, minutes);
    }

    private MettreContactsSousSuiviCommande commande(List<UUID> patients) {
        return new MettreContactsSousSuiviCommande(locataire, patients, saisie(), CONSEILLERE);
    }

    private SaisiePortageVue saisie() {
        return new SaisiePortageVue(Optional.of(epc), Optional.of(AUJOURDHUI), Optional.empty());
    }

    private static List<ErreurChamp> erreurs(ThrowingCallable action) {
        return catchThrowableOfType(ValidationEchouee.class, action).erreurs();
    }

    private static Horloge horloge() {
        return new Horloge() {
            @Override
            public Instant maintenant() {
                return Instant.parse("2026-11-02T14:00:00Z");
            }

            @Override
            public LocalDate aujourdhui() {
                return AUJOURDHUI;
            }
        };
    }
}
