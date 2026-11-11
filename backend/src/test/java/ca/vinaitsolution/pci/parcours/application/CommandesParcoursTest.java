package ca.vinaitsolution.pci.parcours.application;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.commande.AdmettreCommande;
import ca.vinaitsolution.pci.parcours.application.commande.PasserCommande;
import ca.vinaitsolution.pci.parcours.application.commande.gestionnaire.AdmettreGestionnaire;
import ca.vinaitsolution.pci.parcours.application.commande.gestionnaire.PasserGestionnaire;
import ca.vinaitsolution.pci.parcours.application.requete.ListerSejoursRequete;
import ca.vinaitsolution.pci.parcours.application.requete.gestionnaire.ListerSejoursGestionnaire;
import ca.vinaitsolution.pci.parcours.application.vue.AdmissionVue;
import ca.vinaitsolution.pci.parcours.application.vue.PassageVue;
import ca.vinaitsolution.pci.parcours.application.vue.SejourVue;
import ca.vinaitsolution.pci.parcours.domaine.entite.Sejour;
import ca.vinaitsolution.pci.parcours.domaine.exception.SejourIntrouvable;
import ca.vinaitsolution.pci.parcours.domaine.valeur.Mouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NatureMouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.SejourId;
import ca.vinaitsolution.pci.parcours.domaine.valeur.UniteRef;
import ca.vinaitsolution.pci.parcours.doublure.SejourRepositoryMemoire;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Admission, transfert et sortie par les cas d'utilisation du parcours (ST-01, A01 à A03). */
class CommandesParcoursTest {

    private static final LocalDateTime ADMIS = LocalDateTime.parse("2026-11-02T08:30");
    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final UUID identifiant = UUID.randomUUID();
    private final String installation = UUID.randomUUID().toString();
    private final String patient = UUID.randomUUID().toString();
    private final String urgence = UUID.randomUUID().toString();
    private final SejourRepositoryMemoire sejours = new SejourRepositoryMemoire();
    private final AdmettreGestionnaire admission = new AdmettreGestionnaire(sejours, () -> identifiant);
    private final PasserGestionnaire passage = new PasserGestionnaire(sejours);

    @Test
    void doitAdmettreLePatientDansLUniteAuMomentTransmis() {
        // Act
        SejourId id = admission.traiter(new AdmettreCommande(locataire, new AdmissionVue(patient, installation, "V-1",
                urgence, ADMIS)));

        // Assert
        assertThat(id.valeur()).isEqualTo(identifiant);
        assertThat(sejours.tous()).singleElement().satisfies(sejour -> {
            assertThat(sejour.contexte().patient()).isEqualTo(new PatientRef(UUID.fromString(patient)));
            assertThat(sejour.historique().mouvements()).containsExactly(new Mouvement(
                    new UniteRef(UUID.fromString(urgence)), ADMIS, NatureMouvement.ADMISSION));
        });
    }

    @Test
    void doitTransfererQuandLePassagePorteUneUnite() {
        // Arrange
        admettre();
        String medecine = UUID.randomUUID().toString();

        // Act
        passage.traiter(new PasserCommande(locataire, new PassageVue(installation, "V-1", Optional.of(medecine),
                ADMIS.plusHours(6))));

        // Assert
        assertThat(seul().historique().mouvements()).last().isEqualTo(new Mouvement(
                new UniteRef(UUID.fromString(medecine)), ADMIS.plusHours(6), NatureMouvement.TRANSFERT));
    }

    @Test
    void doitFaireSortirQuandLePassageNePortePasDUnite() {
        // Arrange
        admettre();

        // Act
        passage.traiter(new PasserCommande(locataire, new PassageVue(installation, "V-1", Optional.empty(),
                ADMIS.plusDays(2))));

        // Assert
        assertThat(seul().historique().sortie()).contains(ADMIS.plusDays(2));
    }

    @Test
    void doitRefuserLePassageDUnSejourInconnu() {
        // Arrange
        PasserCommande commande = new PasserCommande(locataire, new PassageVue(installation, "V-404", Optional.empty(),
                ADMIS));

        // Act & Assert
        assertThatExceptionOfType(SejourIntrouvable.class).isThrownBy(() -> passage.traiter(commande));
    }

    @Test
    void doitListerLesSejoursDuPatientParLaLecture() {
        // Arrange
        SejourVue vue = new SejourVue(identifiant, UUID.fromString(installation), "V-1", ADMIS, Optional.empty(), List.of());
        ListerSejoursGestionnaire liste = new ListerSejoursGestionnaire((tenant, refPatient) ->
                tenant.equals(locataire) ? List.of(vue) : List.of());

        // Act
        List<SejourVue> sejoursDuPatient = liste.traiter(new ListerSejoursRequete(locataire,
                new PatientRef(UUID.fromString(patient))));

        // Assert
        assertThat(sejoursDuPatient).containsExactly(vue);
    }

    private void admettre() {
        admission.traiter(new AdmettreCommande(locataire, new AdmissionVue(patient, installation, "V-1", urgence, ADMIS)));
    }

    private Sejour seul() {
        return sejours.tous().getFirst();
    }
}
