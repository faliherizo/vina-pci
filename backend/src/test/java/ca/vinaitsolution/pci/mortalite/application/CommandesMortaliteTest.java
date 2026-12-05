package ca.vinaitsolution.pci.mortalite.application;

import ca.vinaitsolution.pci.patient.doublure.EquivalencesPatientsFixes;
import ca.vinaitsolution.pci.mortalite.doublure.MortaliteFabrique;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.mortalite.application.commande.DeclarerDecesCommande;
import ca.vinaitsolution.pci.mortalite.application.commande.RetirerDecesCommande;
import ca.vinaitsolution.pci.mortalite.application.commande.gestionnaire.DeclarerDecesGestionnaire;
import ca.vinaitsolution.pci.mortalite.application.commande.gestionnaire.RetirerDecesGestionnaire;
import ca.vinaitsolution.pci.mortalite.application.requete.LireDecesRequete;
import ca.vinaitsolution.pci.mortalite.application.requete.gestionnaire.LireDecesGestionnaire;
import ca.vinaitsolution.pci.mortalite.application.vue.DecesVue;
import ca.vinaitsolution.pci.mortalite.application.vue.SaisieDecesVue;
import ca.vinaitsolution.pci.mortalite.domaine.exception.DecesDejaDeclare;
import ca.vinaitsolution.pci.mortalite.domaine.exception.DecesDejaRetire;
import ca.vinaitsolution.pci.mortalite.domaine.exception.DecesIntrouvable;
import ca.vinaitsolution.pci.mortalite.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.DecesId;
import ca.vinaitsolution.pci.mortalite.doublure.DecesMemoire;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsCasFixes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

/** Déclaration, retrait et lecture du décès (ST-22 : CA-1, CA-6 ; règles 1 et 2). */
class CommandesMortaliteTest {

    private static final Acteur CONSEILLERE = new Acteur("conseillere-1");

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final DecesMemoire memoire = new DecesMemoire();
    private final VoisinsCasFixes voisins = new VoisinsCasFixes();
    private final DeclarerDecesGestionnaire declaration = new DeclarerDecesGestionnaire(memoire,
            new DeclarerDecesGestionnaire.Voisins(voisins, voisins, voisins),
            new DeclarerDecesGestionnaire.Services(UUID::randomUUID, new HorlogeMortalite()));
    private final RetirerDecesGestionnaire retrait = new RetirerDecesGestionnaire(memoire, voisins, new HorlogeMortalite());
    private final EquivalencesPatientsFixes equivalences = new EquivalencesPatientsFixes();
    private final LireDecesGestionnaire lecture = new LireDecesGestionnaire(memoire, voisins, voisins, equivalences);
    private final UUID hull = UUID.randomUUID();
    private UUID patient;

    @BeforeEach
    void configurer() {
        patient = voisins.patient();
        voisins.installation(hull, true);
    }

    @Test
    void doitDeclarerUnDecesVisibleDansLaFiche() {
        // Arrange
        DeclarerDecesCommande commande = commande(saisie(Optional.of(hull), HorlogeMortalite.AUJOURDHUI, " Choc septique ", "CONTRIBUTIVE"));

        // Act
        DecesId cree = declaration.traiter(commande);

        // Assert
        assertThat(lecture.traiter(new LireDecesRequete(locataire, patient))).get()
                .extracting(DecesVue::id, vue -> vue.constat().installationId(), vue -> vue.constat().cause(), vue -> vue.constat().imputabilite())
                .containsExactly(cree.valeur(), hull, Optional.of("Choc septique"), "CONTRIBUTIVE");
    }

    @Test
    void doitRefuserUnSecondDecesActif() {
        // Arrange
        declaration.traiter(commande(saisie(Optional.of(hull), LocalDate.parse("2026-10-20"), "Choc septique", "ATTRIBUABLE")));
        DeclarerDecesCommande seconde = commande(saisie(Optional.of(hull), LocalDate.parse("2026-10-21"), "Arrêt", "NON_LIEE"));

        // Act & Assert
        assertThatThrownBy(() -> declaration.traiter(seconde)).isInstanceOf(DecesDejaDeclare.class);
    }

    @Test
    void doitSignalerToutesLesErreursDeChampEnsemble() {
        // Arrange
        DeclarerDecesCommande vide = commande(new SaisieDecesVue(Optional.empty(), Optional.empty(), Optional.of("  "), Optional.empty()));

        // Act & Assert
        assertThatThrownBy(() -> declaration.traiter(vide)).isInstanceOfSatisfying(ValidationEchouee.class, erreur ->
                assertThat(erreur.erreurs()).extracting(ErreurChamp::champ, ErreurChamp::code).containsExactly(
                        tuple("installationId", "mortalite.installation-requise"),
                        tuple("date", "mortalite.date-requise"),
                        tuple("cause", "mortalite.cause-requise"),
                        tuple("imputabilite", "mortalite.imputabilite-requise")));
    }

    @Test
    void doitRefuserUneInstallationHorsPorteeUneDateFutureUneCauseTropLongueEtUneImputabiliteInconnue() {
        // Arrange
        UUID gatineau = UUID.randomUUID();
        voisins.installation(gatineau, true);
        voisins.limiterA(Set.of(hull));
        DeclarerDecesCommande invalide = commande(saisie(Optional.of(gatineau), HorlogeMortalite.AUJOURDHUI.plusDays(1), "x".repeat(251),
                "PROBABLE"));

        // Act & Assert
        assertThatThrownBy(() -> declaration.traiter(invalide)).isInstanceOfSatisfying(ValidationEchouee.class, erreur ->
                assertThat(erreur.erreurs()).extracting(ErreurChamp::code).containsExactly("mortalite.installation-hors-portee",
                        "mortalite.date-future", "mortalite.cause-trop-longue", "mortalite.imputabilite-inconnue"));
    }

    @Test
    void doitRefuserUneInstallationInconnueDuTenant() {
        // Arrange
        DeclarerDecesCommande inconnue = commande(saisie(Optional.of(UUID.randomUUID()), HorlogeMortalite.AUJOURDHUI, "Arrêt", "NON_LIEE"));

        // Act & Assert
        assertThatThrownBy(() -> declaration.traiter(inconnue)).isInstanceOfSatisfying(ValidationEchouee.class, erreur ->
                assertThat(erreur.erreurs()).extracting(ErreurChamp::code).containsExactly("mortalite.installation-hors-portee"));
    }

    @Test
    void doitRefuserUnPatientInconnuDuTenant() {
        // Arrange
        DeclarerDecesCommande sansPatient = new DeclarerDecesCommande(locataire, UUID.randomUUID(),
                saisie(Optional.of(hull), HorlogeMortalite.AUJOURDHUI, "Arrêt", "NON_LIEE"), CONSEILLERE);

        // Act & Assert
        assertThatThrownBy(() -> declaration.traiter(sansPatient)).isInstanceOf(PatientInconnu.class);
    }

    @Test
    void doitRetirerUnDecesPuisPermettreUneNouvelleDeclaration() {
        // Arrange
        DecesId errone = declaration.traiter(commande(saisie(Optional.of(hull), LocalDate.parse("2026-10-20"), "Arrêt", "NON_LIEE")));

        // Act
        retrait.traiter(new RetirerDecesCommande(locataire, patient, errone.valeur(), CONSEILLERE));

        // Assert
        assertThat(lecture.traiter(new LireDecesRequete(locataire, patient))).isEmpty();
        assertThat(declaration.traiter(commande(saisie(Optional.of(hull), LocalDate.parse("2026-10-21"), "Arrêt", "NON_LIEE")))).isNotNull();
        RetirerDecesCommande deuxieme = new RetirerDecesCommande(locataire, patient, errone.valeur(), CONSEILLERE);
        assertThatThrownBy(() -> retrait.traiter(deuxieme)).isInstanceOf(DecesDejaRetire.class);
    }

    @Test
    void doitTraiterCommeIntrouvableUnDecesDUnAutrePatient() {
        // Arrange
        DecesId deces = declaration.traiter(commande(saisie(Optional.of(hull), LocalDate.parse("2026-10-20"), "Arrêt", "NON_LIEE")));
        RetirerDecesCommande autrePatient = new RetirerDecesCommande(locataire, UUID.randomUUID(), deces.valeur(), CONSEILLERE);

        // Act & Assert
        assertThatThrownBy(() -> retrait.traiter(autrePatient)).isInstanceOf(DecesIntrouvable.class);
    }

    @Test
    void doitTraiterCommeIntrouvableUnDecesHorsPortee() {
        // Arrange
        DecesId deces = declaration.traiter(commande(saisie(Optional.of(hull), LocalDate.parse("2026-10-20"), "Arrêt", "NON_LIEE")));
        voisins.limiterA(Set.of(UUID.randomUUID()));
        RetirerDecesCommande horsPortee = new RetirerDecesCommande(locataire, patient, deces.valeur(), CONSEILLERE);

        // Act & Assert
        assertThatThrownBy(() -> retrait.traiter(horsPortee)).isInstanceOf(DecesIntrouvable.class);
    }

    @Test
    void doitMasquerDansLaFicheUnDecesHorsPortee() {
        // Arrange
        declaration.traiter(commande(saisie(Optional.of(hull), LocalDate.parse("2026-10-20"), "Arrêt", "NON_LIEE")));
        voisins.limiterA(Set.of(UUID.randomUUID()));

        // Act
        Optional<DecesVue> lu = lecture.traiter(new LireDecesRequete(locataire, patient));

        // Assert
        assertThat(lu).isEmpty();
    }

    private DeclarerDecesCommande commande(SaisieDecesVue saisie) {
        return new DeclarerDecesCommande(locataire, patient, saisie, CONSEILLERE);
    }

    private static SaisieDecesVue saisie(Optional<UUID> installation, LocalDate date, String cause, String imputabilite) {
        return new SaisieDecesVue(installation, Optional.of(date), Optional.of(cause), Optional.of(imputabilite));
    }

    @Test
    void doitMontrerLeDecesDUnDossierAbsorbe() {
        // Arrange
        UUID absorbe = UUID.randomUUID();
        memoire.ajouter(MortaliteFabrique.deces(locataire, absorbe, hull, LocalDate.parse("2026-10-01")));
        equivalences.fusionner(locataire, patient.toString(), absorbe.toString());

        // Act
        Optional<DecesVue> lu = lecture.traiter(new LireDecesRequete(locataire, patient));

        // Assert
        assertThat(lu).get().extracting(DecesVue::patientId).isEqualTo(absorbe);
    }

    @Test
    void doitPreferLeDecesDuSurvivant() {
        // Arrange
        UUID absorbe = UUID.randomUUID();
        memoire.ajouter(MortaliteFabrique.deces(locataire, absorbe, hull, LocalDate.parse("2026-10-01")));
        memoire.ajouter(MortaliteFabrique.deces(locataire, patient, hull, LocalDate.parse("2026-10-02")));
        equivalences.fusionner(locataire, patient.toString(), absorbe.toString());

        // Act
        Optional<DecesVue> lu = lecture.traiter(new LireDecesRequete(locataire, patient));

        // Assert
        assertThat(lu).get().extracting(DecesVue::patientId).isEqualTo(patient);
    }
}
