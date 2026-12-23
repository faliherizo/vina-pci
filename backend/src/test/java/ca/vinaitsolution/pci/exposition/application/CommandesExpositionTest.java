package ca.vinaitsolution.pci.exposition.application;

import ca.vinaitsolution.pci.patient.doublure.EquivalencesPatientsFixes;
import ca.vinaitsolution.pci.exposition.doublure.ExpositionFabrique;
import ca.vinaitsolution.pci.exposition.application.vue.ExpositionVue;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.commande.DeclarerExpositionCommande;
import ca.vinaitsolution.pci.exposition.application.commande.DefinirDenombrementsCommande;
import ca.vinaitsolution.pci.exposition.application.commande.DesignerTypesExpositionCommande;
import ca.vinaitsolution.pci.exposition.application.commande.RetirerExpositionCommande;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.ChirurgiensGestionnaire;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.DeclarerExpositionGestionnaire;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.DefinirDenombrementsGestionnaire;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.DesignerTypesExpositionGestionnaire;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.RetirerExpositionGestionnaire;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.ValeursExpositionGestionnaire;
import ca.vinaitsolution.pci.exposition.application.requete.CalculerDenominateursRequete;
import ca.vinaitsolution.pci.exposition.application.requete.LireParametresExpositionRequete;
import ca.vinaitsolution.pci.exposition.application.requete.ListerExpositionsRequete;
import ca.vinaitsolution.pci.exposition.application.requete.gestionnaire.CalculerDenominateursGestionnaire;
import ca.vinaitsolution.pci.exposition.application.requete.gestionnaire.LireParametresExpositionGestionnaire;
import ca.vinaitsolution.pci.exposition.application.requete.gestionnaire.ListerExpositionsGestionnaire;
import ca.vinaitsolution.pci.exposition.application.vue.DenombrementVue;
import ca.vinaitsolution.pci.exposition.application.vue.DenominateursVue;
import ca.vinaitsolution.pci.exposition.application.vue.ParametresExpositionVue;
import ca.vinaitsolution.pci.exposition.application.vue.SaisieExpositionVue;
import ca.vinaitsolution.pci.exposition.domaine.entite.ParametresExposition;
import ca.vinaitsolution.pci.exposition.domaine.exception.ExpositionIntrouvable;
import ca.vinaitsolution.pci.exposition.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.exposition.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Denombrements;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ExpositionId;
import ca.vinaitsolution.pci.exposition.domaine.entite.Exposition;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PrecisionsIntervention;
import ca.vinaitsolution.pci.exposition.doublure.ExpositionMemoire;
import ca.vinaitsolution.pci.patient.doublure.CataloguesPatientFixes;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsCasFixes;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsSurveillanceFixes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.tuple;

/** Déclaration, retrait, paramètres et dénominateurs (ST-03 bis : CA-1 à CA-3, CA-5 ; règles 1 à 4). */
class CommandesExpositionTest {

    private static final Instant MAINTENANT = Instant.parse("2026-03-20T14:00:00Z");
    private static final LocalDate AUJOURDHUI = LocalDate.parse("2026-03-20");
    private static final Acteur CONSEILLERE = new Acteur("conseillere-1");

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final ExpositionMemoire memoire = new ExpositionMemoire();
    private final VoisinsSurveillanceFixes catalogues = new VoisinsSurveillanceFixes();
    private final VoisinsCasFixes voisins = new VoisinsCasFixes();
    private final ValeursExpositionGestionnaire valeurs = new ValeursExpositionGestionnaire(catalogues);
    private final CataloguesPatientFixes referentiel = new CataloguesPatientFixes();
    private final ChirurgiensGestionnaire chirurgiens = new ChirurgiensGestionnaire(referentiel, referentiel);
    private final DeclarerExpositionGestionnaire declaration = new DeclarerExpositionGestionnaire(memoire, memoire,
            new DeclarerExpositionGestionnaire.Voisins(voisins, voisins, new DeclarerExpositionGestionnaire.Catalogues(valeurs, chirurgiens),
                    voisins),
            new DeclarerExpositionGestionnaire.Services(UUID::randomUUID, horloge()));
    private final RetirerExpositionGestionnaire retrait = new RetirerExpositionGestionnaire(memoire, voisins, horloge());
    private final UUID hull = UUID.randomUUID();
    private final UUID gatineau = UUID.randomUUID();
    private final UUID ventilateur = UUID.randomUUID();
    private final UUID intervention = UUID.randomUUID();
    private UUID types;
    private UUID patient;

    @BeforeEach
    void configurer() {
        patient = voisins.patient();
        voisins.installation(hull, true);
        voisins.installation(gatineau, true);
        types = catalogues.catalogue("types-exposition");
        catalogues.valeur(types, ventilateur, true);
        catalogues.valeur(types, intervention, true);
        memoire.enregistrer(new ParametresExposition(locataire, Optional.of(new CatalogueRef(types)), Denombrements.AUCUN));
    }

    @Test
    void doitDeclarerUneExpositionSaisie() {
        // Act
        ExpositionId id = declarer(LocalDateTime.parse("2026-03-01T08:00"));

        // Assert
        assertThat(memoire.charger(locataire, id)).get().satisfies(exposition -> {
            assertThat(exposition.declaration().origine().provenance().name()).isEqualTo("SAISIE");
            assertThat(exposition.declaration().origine().signature().auteur()).isEqualTo(CONSEILLERE);
        });
    }

    @Test
    void doitConserverLeCodeDuChirurgienChoisiSansTypeDeChirurgieVide() {
        // Arrange
        referentiel.designer(ChirurgiensGestionnaire.ROLE, referentiel.catalogue("chirurgiens"));
        UUID roy = referentiel.valeur(chirurgiens.catalogue(locataire).orElseThrow(), "C100", "Dre Roy", true);
        SaisieExpositionVue saisie = new SaisieExpositionVue(Optional.of(ventilateur), Optional.of(hull), Optional.of(LocalDateTime.parse("2026-03-01T08:00")),
                new SaisieExpositionVue.PrecisionsSaisies(Optional.of(roy), Optional.of("   ")));

        // Act
        ExpositionId id = declaration.traiter(new DeclarerExpositionCommande(locataire, patient, saisie, CONSEILLERE));

        // Assert
        assertThat(memoire.charger(locataire, id)).get().extracting(Exposition::precisions).isEqualTo(new PrecisionsIntervention(
                Optional.of(new PrecisionsIntervention.Chirurgien("C100")), Optional.empty()));
    }

    @Test
    void doitAccepterUnTypeDeChirurgieDeVingtCaracteres() {
        // Arrange
        SaisieExpositionVue saisie = new SaisieExpositionVue(Optional.of(ventilateur), Optional.of(hull), Optional.of(LocalDateTime.parse("2026-03-01T08:00")),
                new SaisieExpositionVue.PrecisionsSaisies(Optional.empty(), Optional.of("T".repeat(20))));

        // Act
        ExpositionId id = declaration.traiter(new DeclarerExpositionCommande(locataire, patient, saisie, CONSEILLERE));

        // Assert
        assertThat(memoire.charger(locataire, id)).get().extracting(Exposition::precisions)
                .isEqualTo(new PrecisionsIntervention(Optional.empty(), Optional.of("T".repeat(20))));
    }

    @Test
    void doitRefuserUnChirurgienHorsDuCatalogueEtUnTypeDeChirurgieTropLong() {
        // Arrange
        SaisieExpositionVue saisie = new SaisieExpositionVue(Optional.of(ventilateur), Optional.of(hull), Optional.of(LocalDateTime.parse("2026-03-01T08:00")),
                new SaisieExpositionVue.PrecisionsSaisies(Optional.of(UUID.randomUUID()), Optional.of("T".repeat(21))));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> declaration.traiter(new DeclarerExpositionCommande(locataire, patient, saisie, CONSEILLERE)))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::champ, ErreurChamp::code).containsExactly(
                        tuple("chirurgienId", "exposition.chirurgien-inconnu"), tuple("typeChirurgie", "exposition.precision-invalide")));
    }

    @Test
    void doitRefuserUnPatientInconnu() {
        // Arrange
        DeclarerExpositionCommande commande = new DeclarerExpositionCommande(locataire, UUID.randomUUID(), saisie(hull,
                LocalDateTime.parse("2026-03-01T08:00")), CONSEILLERE);

        // Act & Assert
        assertThatExceptionOfType(PatientInconnu.class).isThrownBy(() -> declaration.traiter(commande));
    }

    @Test
    void doitRendreLesErreursDeChampManquantesEnsemble() {
        // Arrange
        DeclarerExpositionCommande vide = new DeclarerExpositionCommande(locataire, patient, new SaisieExpositionVue(Optional.empty(),
                Optional.empty(), Optional.empty()), CONSEILLERE);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> declaration.traiter(vide))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::code).containsExactly(
                        "exposition.type-requis", "exposition.installation-requise", "exposition.debut-requis"));
    }

    @Test
    void doitRefuserUnTypeInconnuUneInstallationHorsPorteeEtUnDebutFutur() {
        // Arrange
        voisins.limiterA(Set.of(hull));
        DeclarerExpositionCommande invalide = new DeclarerExpositionCommande(locataire, patient, new SaisieExpositionVue(
                Optional.of(UUID.randomUUID()), Optional.of(gatineau), Optional.of(LocalDateTime.parse("2026-03-21T00:00"))), CONSEILLERE);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> declaration.traiter(invalide))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::code).containsExactly(
                        "exposition.type-inconnu", "exposition.installation-hors-portee", "exposition.debut-futur"));
    }

    @Test
    void doitRefuserUneInstallationInconnueDuTenant() {
        // Arrange
        DeclarerExpositionCommande inconnue = new DeclarerExpositionCommande(locataire, patient, saisie(UUID.randomUUID(),
                LocalDateTime.parse("2026-03-01T08:00")), CONSEILLERE);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> declaration.traiter(inconnue))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::champ).containsExactly("installationId"));
    }

    @Test
    void doitRetirerUneExpositionDuPatient() {
        // Arrange
        ExpositionId id = declarer(LocalDateTime.parse("2026-03-01T08:00"));

        // Act
        retirer(id, patient, Optional.of(LocalDateTime.parse("2026-03-04T08:00")));

        // Assert
        assertThat(memoire.charger(locataire, id)).get().satisfies(exposition -> assertThat(exposition.retrait()).isPresent());
    }

    @Test
    void doitCacherLExpositionDUnAutrePatient() {
        // Arrange
        ExpositionId id = declarer(LocalDateTime.parse("2026-03-01T08:00"));

        // Act & Assert
        assertThatExceptionOfType(ExpositionIntrouvable.class)
                .isThrownBy(() -> retirer(id, UUID.randomUUID(), Optional.of(LocalDateTime.parse("2026-03-04T08:00"))));
    }

    @Test
    void doitCacherLExpositionHorsDeLaPortee() {
        // Arrange
        ExpositionId id = declarer(LocalDateTime.parse("2026-03-01T08:00"));
        voisins.limiterA(Set.of(gatineau));

        // Act & Assert
        assertThatExceptionOfType(ExpositionIntrouvable.class)
                .isThrownBy(() -> retirer(id, patient, Optional.of(LocalDateTime.parse("2026-03-04T08:00"))));
    }

    @Test
    void doitExigerUneFin() {
        // Arrange
        ExpositionId id = declarer(LocalDateTime.parse("2026-03-01T08:00"));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> retirer(id, patient, Optional.empty()))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::code).containsExactly("exposition.fin-requise"));
    }

    @Test
    void doitRefuserUneFinFuture() {
        // Arrange
        ExpositionId id = declarer(LocalDateTime.parse("2026-03-01T08:00"));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> retirer(id, patient, Optional.of(LocalDateTime.parse("2026-03-21T08:00"))))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::code).containsExactly("exposition.fin-future"));
    }

    @Test
    void doitDesignerUnCatalogueConnuSeulement() {
        // Arrange
        DesignerTypesExpositionGestionnaire designation = new DesignerTypesExpositionGestionnaire(memoire, valeurs);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> designation.traiter(new DesignerTypesExpositionCommande(
                locataire, Optional.of(UUID.randomUUID())))).satisfies(erreur -> assertThat(erreur.erreurs())
                .extracting(ErreurChamp::champ).containsExactly("catalogueTypesId"));
    }

    @Test
    void doitDesignerUnCatalogueConnu() {
        // Arrange
        DesignerTypesExpositionGestionnaire designation = new DesignerTypesExpositionGestionnaire(memoire, valeurs);

        // Act
        designation.traiter(new DesignerTypesExpositionCommande(locataire, Optional.of(types)));

        // Assert
        assertThat(memoire.charger(locataire).types()).contains(new CatalogueRef(types));
    }

    @Test
    void doitRetirerLaDesignation() {
        // Arrange
        DesignerTypesExpositionGestionnaire designation = new DesignerTypesExpositionGestionnaire(memoire, valeurs);

        // Act
        designation.traiter(new DesignerTypesExpositionCommande(locataire, Optional.empty()));

        // Assert
        assertThat(memoire.charger(locataire).types()).isEmpty();
    }

    @Test
    void doitDefinirLesModesDeDenombrement() {
        // Arrange
        DefinirDenombrementsGestionnaire denombrements = new DefinirDenombrementsGestionnaire(memoire, valeurs);

        // Act
        denombrements.traiter(new DefinirDenombrementsCommande(locataire, List.of(mode(ventilateur, "JOURS"), mode(intervention, "EVENEMENTS"))));

        // Assert
        assertThat(memoire.charger(locataire).denombrements().modes()).hasSize(2);
    }

    @Test
    void doitRefuserDesModesInvalidesSansDoublonDErreur() {
        // Arrange
        DefinirDenombrementsGestionnaire denombrements = new DefinirDenombrementsGestionnaire(memoire, valeurs);
        List<DenombrementVue> invalides = List.of(mode(ventilateur, "HEURES"), mode(ventilateur, "JOURS"),
                new DenombrementVue(Optional.empty(), Optional.empty()));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> denombrements.traiter(new DefinirDenombrementsCommande(
                locataire, invalides))).satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::code).containsExactly(
                "exposition.denombrement.mode-inconnu", "exposition.denombrement.type-inconnu", "exposition.denombrement.type-en-double"));
    }

    @Test
    void doitCalculerLesDenominateursDeLaPortee() {
        // Arrange
        new DefinirDenombrementsGestionnaire(memoire, valeurs).traiter(new DefinirDenombrementsCommande(locataire,
                List.of(mode(ventilateur, "JOURS"), mode(intervention, "EVENEMENTS"))));
        ExpositionId id = declarer(LocalDateTime.parse("2026-03-10T09:00"));
        retirer(id, patient, Optional.of(LocalDateTime.parse("2026-03-13T07:00")));

        // Act
        Optional<DenominateursVue> denominateurs = calcul().traiter(new CalculerDenominateursRequete(locataire, hull,
                Optional.of(LocalDate.parse("2026-03-01")), Optional.of(LocalDate.parse("2026-03-31"))));

        // Assert
        assertThat(denominateurs).get().satisfies(vue -> {
            assertThat(vue.patientsJours()).isEqualTo(42);
            assertThat(vue.valeurs()).extracting(DenominateursVue.Valeur::valeur).containsExactlyInAnyOrder(3L, 0L);
        });
    }

    @Test
    void doitCacherLesDenominateursHorsDeLaPortee() {
        // Arrange
        voisins.limiterA(Set.of(hull));

        // Act
        Optional<DenominateursVue> denominateurs = calcul().traiter(new CalculerDenominateursRequete(locataire, gatineau,
                Optional.of(LocalDate.parse("2026-03-01")), Optional.of(LocalDate.parse("2026-03-31"))));

        // Assert
        assertThat(denominateurs).isEmpty();
    }

    @Test
    void doitExigerLesBornesDeLaPeriode() {
        // Arrange
        CalculerDenominateursRequete sansBornes = new CalculerDenominateursRequete(locataire, hull, Optional.empty(), Optional.empty());

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> calcul().traiter(sansBornes))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::champ).containsExactly("debut", "fin"));
    }

    @Test
    void doitRefuserUnePeriodeTropLongue() {
        // Arrange
        CalculerDenominateursRequete annee = new CalculerDenominateursRequete(locataire, hull, Optional.of(LocalDate.parse("2026-01-01")),
                Optional.of(LocalDate.parse("2027-01-02")));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> calcul().traiter(annee))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::code).containsExactly("exposition.periode.invalide"));
    }

    @Test
    void doitListerLesExpositionsEtPublierLesParametres() {
        // Arrange
        declarer(LocalDateTime.parse("2026-03-01T08:00"));
        new DefinirDenombrementsGestionnaire(memoire, valeurs).traiter(new DefinirDenombrementsCommande(locataire,
                List.of(mode(ventilateur, "JOURS"))));

        // Act
        ParametresExpositionVue vue = new LireParametresExpositionGestionnaire(memoire, catalogues, valeurs, chirurgiens)
                .traiter(new LireParametresExpositionRequete(locataire));

        // Assert
        assertThat(vue.catalogueTypesId()).contains(types);
        assertThat(vue.types()).hasSize(2);
        assertThat(vue.denombrements()).singleElement().extracting(ParametresExpositionVue.Denombrement::mode).isEqualTo("JOURS");
        assertThat(vue.chirurgiens()).isEqualTo(new ParametresExpositionVue.Chirurgiens(Optional.empty(), List.of()));
        assertThat(new ListerExpositionsGestionnaire(memoire, voisins, chirurgiens, new EquivalencesPatientsFixes()).traiter(new ListerExpositionsRequete(locataire, patient,
                new Pagination(1, 10))).total()).isEqualTo(1);
    }

    @Test
    void doitListerLesExpositionsDesDossiersReunis() {
        // Arrange
        declarer(LocalDateTime.parse("2026-03-10T08:00"));
        Exposition absorbee = ExpositionFabrique.exposition(locataire, ExpositionFabrique.VENTILATEUR, LocalDateTime.parse("2026-03-01T08:00"));
        memoire.ajouter(absorbee);
        ListerExpositionsGestionnaire liste = new ListerExpositionsGestionnaire(memoire, voisins, chirurgiens,
                new EquivalencesPatientsFixes().fusionner(locataire, patient.toString(), absorbee.declaration().patient().valeur().toString()));

        // Act
        Page<ExpositionVue> page = liste.traiter(new ListerExpositionsRequete(locataire, patient, new Pagination(1, 10)));

        // Assert
        assertThat(page.elements()).extracting(ExpositionVue::patientId).containsExactly(patient, absorbee.declaration().patient().valeur());
    }

    private ExpositionId declarer(LocalDateTime debut) {
        return declaration.traiter(new DeclarerExpositionCommande(locataire, patient, saisie(hull, debut), CONSEILLERE));
    }

    private void retirer(ExpositionId exposition, UUID patientVise, Optional<LocalDateTime> fin) {
        retrait.traiter(new RetirerExpositionCommande(locataire, new RetirerExpositionCommande.Cible(patientVise, exposition.valeur()),
                fin, CONSEILLERE));
    }

    private SaisieExpositionVue saisie(UUID installation, LocalDateTime debut) {
        return new SaisieExpositionVue(Optional.of(ventilateur), Optional.of(installation), Optional.of(debut));
    }

    private CalculerDenominateursGestionnaire calcul() {
        return new CalculerDenominateursGestionnaire(memoire, memoire, (tenant, installation, debut, fin) -> 42, voisins);
    }

    private static DenombrementVue mode(UUID type, String nom) {
        return new DenombrementVue(Optional.of(type), Optional.of(nom));
    }

    private static Horloge horloge() {
        return new Horloge() {
            @Override
            public Instant maintenant() {
                return MAINTENANT;
            }

            @Override
            public LocalDate aujourdhui() {
                return AUJOURDHUI;
            }
        };
    }
}
