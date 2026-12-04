package ca.vinaitsolution.pci.patient.application;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.commande.DefusionnerPatientsCommande;
import ca.vinaitsolution.pci.patient.application.commande.FusionnerPatientsCommande;
import ca.vinaitsolution.pci.patient.application.commande.gestionnaire.DefusionnerPatientsGestionnaire;
import ca.vinaitsolution.pci.patient.application.commande.gestionnaire.FusionnerPatientsGestionnaire;
import ca.vinaitsolution.pci.patient.domaine.entite.FusionPatients;
import ca.vinaitsolution.pci.patient.domaine.exception.FusionIntrouvable;
import ca.vinaitsolution.pci.patient.domaine.valeur.FusionId;
import ca.vinaitsolution.pci.patient.domaine.valeur.MotifDefusion;
import ca.vinaitsolution.pci.patient.domaine.valeur.OrigineFusion;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import ca.vinaitsolution.pci.patient.doublure.FusionRepositoryMemoire;
import ca.vinaitsolution.pci.patient.doublure.FusionsFabrique;
import ca.vinaitsolution.pci.patient.doublure.HorlogeFixePatient;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Fusion appliquée sans validation humaine et défusion par le pilote (ST-38, R-3, R-4, R-7). */
class FusionsPatientsTest {

    private static final UUID NOUVELLE = UUID.fromString("0f3c2b1a-0000-4000-8000-00000000f001");
    private static final OrigineFusion ORIGINE = new OrigineFusion("ADT A40 MSG-0001");
    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final PatientId premier = FusionsFabrique.patient();
    private final PatientId second = FusionsFabrique.patient();
    private final PatientId troisieme = FusionsFabrique.patient();
    private final FusionRepositoryMemoire fusions = new FusionRepositoryMemoire();
    private final HorlogeFixePatient horloge = new HorlogeFixePatient(FusionsFabrique.APPLIQUEE_LE);
    private final FusionnerPatientsGestionnaire fusionner = new FusionnerPatientsGestionnaire(fusions, horloge, () -> NOUVELLE);
    private final DefusionnerPatientsGestionnaire defusionner = new DefusionnerPatientsGestionnaire(fusions, horloge);

    @Test
    void doitAppliquerEtTracerLaFusionSansValidationHumaine() {
        // Act
        Optional<FusionId> fusion = fusionner.traiter(new FusionnerPatientsCommande(locataire, premier, second, ORIGINE));

        // Assert
        assertThat(fusion).contains(new FusionId(NOUVELLE));
        assertThat(fusions.trouver(locataire, new FusionId(NOUVELLE))).get().satisfies(trouvee -> {
            assertThat(trouvee.parties()).isEqualTo(new FusionPatients.Parties(premier, second));
            assertThat(trouvee.historique().application())
                    .isEqualTo(new FusionPatients.Application(ORIGINE, FusionsFabrique.APPLIQUEE_LE));
        });
    }

    @Test
    void doitRamenerLesDeuxDossiersAuSurvivantFinal() {
        // Arrange
        fusions.ajouter(FusionsFabrique.fusion(locataire, troisieme, premier));

        // Act
        fusionner.traiter(new FusionnerPatientsCommande(locataire, premier, second, ORIGINE));

        // Assert
        assertThat(fusions.trouver(locataire, new FusionId(NOUVELLE))).get()
                .extracting(FusionPatients::parties).isEqualTo(new FusionPatients.Parties(troisieme, second));
    }

    @Test
    void doitLaisserSansEffetUneFusionDejaAcquise() {
        // Arrange
        fusions.ajouter(FusionsFabrique.fusion(locataire, premier, second));

        // Act
        Optional<FusionId> fusion = fusionner.traiter(new FusionnerPatientsCommande(locataire, premier, second, ORIGINE));

        // Assert
        assertThat(fusion).isEmpty();
        assertThat(fusions.trouver(locataire, new FusionId(NOUVELLE))).isEmpty();
    }

    @Test
    void doitDefaireDepuisLaFicheDeLAbsorbeEnTracantLePilote() {
        // Arrange
        FusionPatients fusion = FusionsFabrique.fusion(locataire, premier, second);
        fusions.ajouter(fusion);
        MotifDefusion motif = new MotifDefusion("Deux personnes distinctes");

        // Act
        defusionner.traiter(new DefusionnerPatientsCommande(locataire, new DefusionnerPatientsCommande.Cible(second, fusion.id()),
                new Acteur("pilote-pci"), motif));

        // Assert
        assertThat(fusions.activeAbsorbant(locataire, second)).isEmpty();
        assertThat(fusions.trouver(locataire, fusion.id())).get().satisfies(defaite -> assertThat(defaite.historique().defusion())
                .contains(new FusionPatients.Defusion(new Acteur("pilote-pci"), FusionsFabrique.APPLIQUEE_LE, motif)));
    }

    @Test
    void doitDefaireDepuisLaFicheDuSurvivant() {
        // Arrange
        FusionPatients fusion = FusionsFabrique.fusion(locataire, premier, second);
        fusions.ajouter(fusion);

        // Act
        defusionner.traiter(new DefusionnerPatientsCommande(locataire, new DefusionnerPatientsCommande.Cible(premier, fusion.id()),
                new Acteur("pilote-pci"), new MotifDefusion("Deux personnes distinctes")));

        // Assert
        assertThat(fusions.activeAbsorbant(locataire, second)).isEmpty();
    }

    @Test
    void doitTaireUneFusionQuiNeConcernePasLePatientDeLaFiche() {
        // Arrange
        FusionPatients fusion = FusionsFabrique.fusion(locataire, premier, second);
        fusions.ajouter(fusion);
        DefusionnerPatientsCommande commande = new DefusionnerPatientsCommande(locataire,
                new DefusionnerPatientsCommande.Cible(troisieme, fusion.id()), new Acteur("pilote-pci"),
                new MotifDefusion("Deux personnes distinctes"));

        // Act & Assert
        assertThatExceptionOfType(FusionIntrouvable.class).isThrownBy(() -> defusionner.traiter(commande));
    }

    @Test
    void doitTaireUneFusionInconnue() {
        // Arrange
        DefusionnerPatientsCommande commande = new DefusionnerPatientsCommande(locataire,
                new DefusionnerPatientsCommande.Cible(premier, new FusionId(UUID.randomUUID())), new Acteur("pilote-pci"),
                new MotifDefusion("Deux personnes distinctes"));

        // Act & Assert
        assertThatExceptionOfType(FusionIntrouvable.class).isThrownBy(() -> defusionner.traiter(commande));
    }
}
