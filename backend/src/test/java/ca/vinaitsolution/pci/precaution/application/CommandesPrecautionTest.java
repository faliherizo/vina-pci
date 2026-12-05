package ca.vinaitsolution.pci.precaution.application;

import ca.vinaitsolution.pci.patient.doublure.EquivalencesPatientsFixes;
import ca.vinaitsolution.pci.precaution.doublure.PrecautionFabrique;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.precaution.application.commande.DeclarerPrecautionCommande;
import ca.vinaitsolution.pci.precaution.application.commande.DesignerParametresPrecautionCommande;
import ca.vinaitsolution.pci.precaution.application.commande.LeverPrecautionCommande;
import ca.vinaitsolution.pci.precaution.application.commande.gestionnaire.ContextePrecautionGestionnaire;
import ca.vinaitsolution.pci.precaution.application.commande.gestionnaire.DeclarerPrecautionGestionnaire;
import ca.vinaitsolution.pci.precaution.application.commande.gestionnaire.DesignerParametresPrecautionGestionnaire;
import ca.vinaitsolution.pci.precaution.application.commande.gestionnaire.LeverPrecautionGestionnaire;
import ca.vinaitsolution.pci.precaution.application.commande.gestionnaire.ValeursPrecautionGestionnaire;
import ca.vinaitsolution.pci.precaution.application.requete.LireParametresPrecautionRequete;
import ca.vinaitsolution.pci.precaution.application.requete.ListerPrecautionsRequete;
import ca.vinaitsolution.pci.precaution.application.requete.gestionnaire.LireParametresPrecautionGestionnaire;
import ca.vinaitsolution.pci.precaution.application.requete.gestionnaire.ListerPrecautionsGestionnaire;
import ca.vinaitsolution.pci.precaution.application.vue.ParametresPrecautionVue;
import ca.vinaitsolution.pci.precaution.application.vue.PrecautionVue;
import ca.vinaitsolution.pci.precaution.domaine.entite.ParametresPrecaution;
import ca.vinaitsolution.pci.precaution.domaine.entite.Precaution;
import ca.vinaitsolution.pci.precaution.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.precaution.domaine.exception.PrecautionDejaLevee;
import ca.vinaitsolution.pci.precaution.domaine.exception.PrecautionIntrouvable;
import ca.vinaitsolution.pci.precaution.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.Levee;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PrecautionId;
import ca.vinaitsolution.pci.precaution.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.precaution.doublure.PrecautionMemoire;
import ca.vinaitsolution.pci.precaution.doublure.VoisinsPrecautionFixes;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Déclaration, levée, portée et paramètres des précautions avec des doublures (ST-04, règles 2, 3, 6, 7 ; CA-2, CA-4, CA-6, CA-7). */
class CommandesPrecautionTest {

    private static final LocalDateTime DEBUT = LocalDateTime.parse("2026-11-02T09:00");
    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final UUID patient = UUID.randomUUID();
    private final UUID hull = UUID.randomUUID();
    private final UUID gatineau = UUID.randomUUID();
    private final UUID contact = UUID.randomUUID();
    private final UUID gouttelettes = UUID.randomUUID();
    private final UUID colonisation = UUID.randomUUID();
    private final UUID negativation = UUID.randomUUID();
    private final UUID creee = UUID.randomUUID();
    private final PrecautionMemoire memoire = new PrecautionMemoire();
    private final VoisinsPrecautionFixes voisins = new VoisinsPrecautionFixes();
    private final ValeursPrecautionGestionnaire valeurs = new ValeursPrecautionGestionnaire(memoire, voisins);
    private final ContextePrecautionGestionnaire contexte = new ContextePrecautionGestionnaire(voisins, voisins, voisins);
    private final DeclarerPrecautionGestionnaire declaration = new DeclarerPrecautionGestionnaire(memoire, valeurs, contexte,
            () -> creee);
    private final LeverPrecautionGestionnaire levee = new LeverPrecautionGestionnaire(memoire, valeurs, contexte);
    private UUID types;
    private UUID motifs;
    private UUID levees;

    @BeforeEach
    void configurer() {
        voisins.patient(patient);
        voisins.installation(hull, true);
        voisins.installation(gatineau, true);
        types = voisins.catalogue("type-precaution");
        motifs = voisins.catalogue("motif");
        levees = voisins.catalogue("motif-levee");
        voisins.valeur(types, contact, true);
        voisins.valeur(types, gouttelettes, false);
        voisins.valeur(motifs, colonisation, true);
        voisins.valeur(levees, negativation, true);
        memoire.enregistrer(new ParametresPrecaution(locataire, new ParametresPrecaution.Designation(
                Optional.of(new CatalogueRef(types)), Optional.of(new CatalogueRef(motifs)), Optional.of(new CatalogueRef(levees)))));
    }

    @Test
    void doitDeclarerUnePrecautionActive() {
        // Act
        PrecautionId id = declaration.traiter(declarer(hull, contact));

        // Assert
        assertThat(id.valeur()).isEqualTo(creee);
        assertThat(memoire.charger(locataire, id)).get().satisfies(precaution -> {
            assertThat(precaution.estActive()).isTrue();
            assertThat(precaution.declaration().installation().valeur()).isEqualTo(hull);
            assertThat(precaution.declaration().motivation().type()).isEqualTo(new ValeurRef(contact));
            assertThat(precaution.declaration().debut()).isEqualTo(DEBUT);
        });
    }

    @Test
    void doitRefuserUnPatientInconnu() {
        // Arrange
        DeclarerPrecautionCommande commande = new DeclarerPrecautionCommande(locataire, UUID.randomUUID(),
                saisie(Optional.of(hull), Optional.of(contact)));

        // Act & Assert
        assertThatExceptionOfType(PatientInconnu.class).isThrownBy(() -> declaration.traiter(commande));
    }

    @Test
    void doitRendreToutesLesErreursDeChampEnsemble() {
        // Arrange
        DeclarerPrecautionCommande commande = new DeclarerPrecautionCommande(locataire, patient,
                new DeclarerPrecautionCommande.Saisie(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty()));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> declaration.traiter(commande))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST).containsExactly(
                        new ErreurChamp("installationId", "precaution.installation-requise"),
                        new ErreurChamp("typeId", "precaution.type-requis"),
                        new ErreurChamp("motifId", "precaution.motif-requis"),
                        new ErreurChamp("debut", "precaution.debut-requis"));
    }

    @Test
    void doitRefuserUnTypeRetireEtUneInstallationInconnue() {
        // Arrange
        DeclarerPrecautionCommande commande = declarer(UUID.randomUUID(), gouttelettes);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> declaration.traiter(commande))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST).containsExactly(
                        new ErreurChamp("installationId", "precaution.installation-inconnue"),
                        new ErreurChamp("typeId", "precaution.type-inconnu"));
    }

    @Test
    void doitRefuserUneInstallationInactive() {
        // Arrange
        UUID fermee = UUID.randomUUID();
        voisins.installation(fermee, false);
        DeclarerPrecautionCommande commande = declarer(fermee, contact);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> declaration.traiter(commande))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("installationId", "precaution.installation-inconnue"));
    }

    @Test
    void doitRefuserUneInstallationHorsDeLaPortee() {
        // Arrange
        voisins.limiterA(gatineau);
        DeclarerPrecautionCommande commande = declarer(hull, contact);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> declaration.traiter(commande))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("installationId", "precaution.installation-inconnue"));
    }

    @Test
    void doitRefuserToutTypeQuandAucunCatalogueNEstDesigne() {
        // Arrange
        memoire.enregistrer(ParametresPrecaution.initiaux(locataire));
        DeclarerPrecautionCommande commande = declarer(hull, contact);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> declaration.traiter(commande))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST).containsExactly(
                        new ErreurChamp("typeId", "precaution.type-inconnu"), new ErreurChamp("motifId", "precaution.motif-inconnu"));
    }

    @Test
    void doitLeverLaPrecautionAvecSonMotif() {
        // Arrange
        PrecautionId id = declaration.traiter(declarer(hull, contact));

        // Act
        levee.traiter(lever(id.valeur(), Optional.of(DEBUT.plusDays(3)), Optional.of(negativation)));

        // Assert
        assertThat(memoire.charger(locataire, id)).get().extracting(Precaution::levee)
                .isEqualTo(Optional.of(new Levee(DEBUT.plusDays(3), new ValeurRef(negativation))));
    }

    @Test
    void doitExigerLaFinEtLeMotifDeLevee() {
        // Arrange
        PrecautionId id = declaration.traiter(declarer(hull, contact));
        LeverPrecautionCommande commande = lever(id.valeur(), Optional.empty(), Optional.empty());

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> levee.traiter(commande))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST).containsExactly(
                        new ErreurChamp("fin", "precaution.fin-requise"),
                        new ErreurChamp("motifLevee", "precaution.motif-levee-requis"));
    }

    @Test
    void doitRefuserUneSecondeLevee() {
        // Arrange
        PrecautionId id = declaration.traiter(declarer(hull, contact));
        levee.traiter(lever(id.valeur(), Optional.of(DEBUT.plusDays(1)), Optional.of(negativation)));
        LeverPrecautionCommande seconde = lever(id.valeur(), Optional.of(DEBUT.plusDays(2)), Optional.of(negativation));

        // Act & Assert
        assertThatExceptionOfType(PrecautionDejaLevee.class).isThrownBy(() -> levee.traiter(seconde));
    }

    @Test
    void doitIgnorerLaPrecautionDUnAutrePatient() {
        // Arrange
        PrecautionId id = declaration.traiter(declarer(hull, contact));
        LeverPrecautionCommande commande = new LeverPrecautionCommande(locataire, UUID.randomUUID(), id.valeur(),
                new LeverPrecautionCommande.Saisie(Optional.of(DEBUT.plusDays(1)), Optional.of(negativation)));

        // Act & Assert
        assertThatExceptionOfType(PrecautionIntrouvable.class).isThrownBy(() -> levee.traiter(commande));
    }

    @Test
    void doitIgnorerLaPrecautionHorsDeLaPorteeDeGestion() {
        // Arrange
        PrecautionId id = declaration.traiter(declarer(hull, contact));
        voisins.limiterA(gatineau);
        LeverPrecautionCommande commande = lever(id.valeur(), Optional.of(DEBUT.plusDays(1)), Optional.of(negativation));

        // Act & Assert
        assertThatExceptionOfType(PrecautionIntrouvable.class).isThrownBy(() -> levee.traiter(commande));
    }

    @Test
    void doitNeListerQueLesPrecautionsDeLaPortee() {
        // Arrange
        declaration.traiter(declarer(hull, contact));
        DeclarerPrecautionGestionnaire seconde = new DeclarerPrecautionGestionnaire(memoire, valeurs, contexte, UUID::randomUUID);
        seconde.traiter(declarer(gatineau, contact));
        voisins.limiterA(gatineau);
        ListerPrecautionsGestionnaire liste = new ListerPrecautionsGestionnaire(memoire, contexte, new EquivalencesPatientsFixes());

        // Act
        Page<PrecautionVue> page = liste.traiter(new ListerPrecautionsRequete(locataire, patient, new Pagination(1, 20)));

        // Assert
        assertThat(page.elements()).extracting(PrecautionVue::installationId).containsExactly(gatineau);
    }

    @Test
    void doitListerLesPrecautionsDesDossiersReunis() {
        // Arrange
        UUID absorbe = UUID.randomUUID();
        declaration.traiter(declarer(hull, contact));
        memoire.ajouter(PrecautionFabrique.precaution(locataire, new PatientRef(absorbe), new InstallationRef(hull)));
        ListerPrecautionsGestionnaire liste = new ListerPrecautionsGestionnaire(memoire, contexte,
                new EquivalencesPatientsFixes().fusionner(locataire, patient.toString(), absorbe.toString()));

        // Act
        Page<PrecautionVue> page = liste.traiter(new ListerPrecautionsRequete(locataire, patient, new Pagination(1, 20)));

        // Assert
        assertThat(page.elements()).extracting(PrecautionVue::patientId).containsExactlyInAnyOrder(patient, absorbe);
    }

    @Test
    void doitRefuserLesPrecautionsDUnPatientInconnuDuTenant() {
        // Arrange
        ListerPrecautionsGestionnaire liste = new ListerPrecautionsGestionnaire(memoire, contexte, new EquivalencesPatientsFixes());
        ListerPrecautionsRequete requete = new ListerPrecautionsRequete(locataire, UUID.randomUUID(), new Pagination(1, 20));

        // Act & Assert
        assertThatExceptionOfType(PatientInconnu.class).isThrownBy(() -> liste.traiter(requete));
    }

    @Test
    void doitDesignerLesCataloguesDuTenant() {
        // Arrange
        DesignerParametresPrecautionGestionnaire designation = new DesignerParametresPrecautionGestionnaire(memoire, voisins);

        // Act
        designation.traiter(new DesignerParametresPrecautionCommande(locataire, Optional.of(motifs), Optional.empty(),
                Optional.of(types)));

        // Assert
        assertThat(memoire.charger(locataire).designation()).isEqualTo(new ParametresPrecaution.Designation(
                Optional.of(new CatalogueRef(motifs)), Optional.empty(), Optional.of(new CatalogueRef(types))));
    }

    @Test
    void doitRefuserDesCataloguesInconnusDuTenant() {
        // Arrange
        DesignerParametresPrecautionGestionnaire designation = new DesignerParametresPrecautionGestionnaire(memoire, voisins);
        DesignerParametresPrecautionCommande commande = new DesignerParametresPrecautionCommande(locataire,
                Optional.of(UUID.randomUUID()), Optional.of(UUID.randomUUID()), Optional.of(UUID.randomUUID()));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> designation.traiter(commande))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST).containsExactly(
                        new ErreurChamp("catalogueTypesId", "precaution.parametres.catalogue-inconnu"),
                        new ErreurChamp("catalogueMotifsId", "precaution.parametres.catalogue-inconnu"),
                        new ErreurChamp("catalogueMotifsLeveeId", "precaution.parametres.catalogue-inconnu"));
    }

    @Test
    void doitLireLesDesignationsEtLesValeursDesCataloguesDesignes() {
        // Arrange
        LireParametresPrecautionGestionnaire lecture = new LireParametresPrecautionGestionnaire(memoire, voisins, valeurs);

        // Act
        ParametresPrecautionVue vue = lecture.traiter(new LireParametresPrecautionRequete(locataire));

        // Assert
        assertThat(vue.designations()).isEqualTo(new ParametresPrecautionVue.Designations(Optional.of(types), Optional.of(motifs),
                Optional.of(levees)));
        assertThat(vue.catalogues()).hasSize(3);
        assertThat(vue.valeurs().types()).extracting(valeur -> valeur.id()).containsExactly(contact, gouttelettes);
        assertThat(vue.valeurs().motifs()).extracting(valeur -> valeur.id()).containsExactly(colonisation);
        assertThat(vue.valeurs().motifsLevee()).extracting(valeur -> valeur.id()).containsExactly(negativation);
    }

    @Test
    void doitNeProposerAucuneValeurSansDesignation() {
        // Arrange
        memoire.enregistrer(ParametresPrecaution.initiaux(locataire));
        LireParametresPrecautionGestionnaire lecture = new LireParametresPrecautionGestionnaire(memoire, voisins, valeurs);

        // Act
        ParametresPrecautionVue vue = lecture.traiter(new LireParametresPrecautionRequete(locataire));

        // Assert
        assertThat(vue.valeurs()).isEqualTo(new ParametresPrecautionVue.Valeurs(List.of(), List.of(), List.of()));
        assertThat(vue.designations().types()).isEmpty();
    }

    private DeclarerPrecautionCommande declarer(UUID installation, UUID type) {
        return new DeclarerPrecautionCommande(locataire, patient, saisie(Optional.of(installation), Optional.of(type)));
    }

    private DeclarerPrecautionCommande.Saisie saisie(Optional<UUID> installation, Optional<UUID> type) {
        return new DeclarerPrecautionCommande.Saisie(installation, type, Optional.of(colonisation), Optional.of(DEBUT));
    }

    private LeverPrecautionCommande lever(UUID precaution, Optional<LocalDateTime> fin, Optional<UUID> motif) {
        return new LeverPrecautionCommande(locataire, patient, precaution, new LeverPrecautionCommande.Saisie(fin, motif));
    }
}
