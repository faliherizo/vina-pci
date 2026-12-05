package ca.vinaitsolution.pci.extraction.application;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.vue.CleExtractionVerifieeVue;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.application.commande.EmettreCleExtractionCommande;
import ca.vinaitsolution.pci.extraction.application.commande.RevoquerCleExtractionCommande;
import ca.vinaitsolution.pci.extraction.application.commande.VerifierCleExtractionCommande;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.EmettreCleExtractionGestionnaire;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.RevoquerCleExtractionGestionnaire;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.VerifierCleExtractionGestionnaire;
import ca.vinaitsolution.pci.extraction.application.requete.ListerClesExtractionRequete;
import ca.vinaitsolution.pci.extraction.application.requete.gestionnaire.ListerClesExtractionGestionnaire;
import ca.vinaitsolution.pci.extraction.application.vue.CleEmiseVue;
import ca.vinaitsolution.pci.extraction.application.vue.EtatCleExtractionVue;
import ca.vinaitsolution.pci.extraction.domaine.entite.CleExtraction;
import ca.vinaitsolution.pci.extraction.domaine.exception.CleExtractionDejaRevoquee;
import ca.vinaitsolution.pci.extraction.domaine.exception.CleExtractionIntrouvable;
import ca.vinaitsolution.pci.extraction.domaine.exception.PlafondClesExtractionAtteint;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CleExtractionId;
import ca.vinaitsolution.pci.extraction.domaine.valeur.EtatCle;
import ca.vinaitsolution.pci.extraction.doublure.CleExtractionMemoire;
import ca.vinaitsolution.pci.extraction.doublure.ExtractionFabrique;
import ca.vinaitsolution.pci.extraction.doublure.GenerateurSecretFixe;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Émission, liste, révocation et vérification des clés d'extraction (ST-45, ADR 0049). */
class GestionnairesExtractionTest {

    private static final UUID ID = UUID.fromString("7b1e9c20-1d2a-4c3b-9e4f-5a6b7c8d9e0f");
    private static final GenerateurSecretFixe SECRETS = new GenerateurSecretFixe();
    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final CleExtractionMemoire cles = new CleExtractionMemoire();
    private final HorlogeExtraction horloge = new HorlogeExtraction(ExtractionFabrique.EMISE);
    private final EmettreCleExtractionGestionnaire emission = new EmettreCleExtractionGestionnaire(cles, SECRETS, () -> ID,
            horloge);
    private final VerifierCleExtractionGestionnaire verification = new VerifierCleExtractionGestionnaire(cles, SECRETS, horloge);
    private final RevoquerCleExtractionGestionnaire revocation = new RevoquerCleExtractionGestionnaire(cles, horloge);
    private final ListerClesExtractionGestionnaire liste = new ListerClesExtractionGestionnaire(cles, horloge);

    @Test
    void doitRemettreLaCleCompleteUneSeuleFoisAvecLEcheanceParDefaut() {
        // Act
        CleEmiseVue emise = emettre(Optional.empty());

        // Assert
        assertThat(emise.id()).isEqualTo(ID);
        assertThat(emise.cle()).isEqualTo("pci_ext_" + locataire.valeur() + "_" + ID + "." + ExtractionFabrique.SECRET.valeur());
        assertThat(emise.expireLe()).isEqualTo(ExtractionFabrique.ECHEANCE);
        assertThat(emise.toString()).doesNotContain(ExtractionFabrique.SECRET.valeur());
        assertThat(cles.charger(locataire, new CleExtractionId(ID))).get()
                .extracting(cle -> cle.emission().proprietaire(), cle -> cle.emission().libelle().valeur())
                .containsExactly(ExtractionFabrique.ANALYSTE, "Classeur mensuel");
    }

    @Test
    void doitAppliquerLaDureeDemandee() {
        // Act
        CleEmiseVue emise = emettre(Optional.of(7));

        // Assert
        assertThat(emise.expireLe()).isEqualTo(Instant.parse("2026-12-08T14:00:00Z"));
    }

    @Test
    void doitRefuserUneCleSansLibelle() {
        // Act & Assert
        assertThatThrownBy(() -> emission.traiter(new EmettreCleExtractionCommande(locataire, Optional.empty(), Optional.empty(),
                ExtractionFabrique.ANALYSTE))).isInstanceOf(ValidationEchouee.class);
    }

    @Test
    void doitOuvrirLaSessionDeLaProprietaireEtConsignerLUtilisation() {
        // Arrange
        String cle = emettre(Optional.empty()).cle();
        horloge.regler(ExtractionFabrique.EMISE.plusSeconds(60));

        // Act
        Optional<CleExtractionVerifieeVue> verifiee = verification.traiter(new VerifierCleExtractionCommande(cle));

        // Assert
        assertThat(verifiee).contains(new CleExtractionVerifieeVue(locataire, ExtractionFabrique.ANALYSTE.sujet(), ID,
                ExtractionFabrique.EMISE, ExtractionFabrique.ECHEANCE));
        assertThat(cles.charger(locataire, new CleExtractionId(ID)).orElseThrow().usage().derniereUtilisation())
                .contains(ExtractionFabrique.EMISE.plusSeconds(60));
        assertThat(new VerifierCleExtractionCommande(cle).toString()).doesNotContain(cle);
    }

    @Test
    void doitRefuserUneCleDontLeSecretDiffereSansConsignerDUtilisation() {
        // Arrange
        String cle = emettre(Optional.empty()).cle();
        String autreSecret = cle.substring(0, cle.indexOf('.') + 1) + "autre-secret-fictif-de-quarante-trois-caract";

        // Act
        Optional<CleExtractionVerifieeVue> refusee = verification.traiter(new VerifierCleExtractionCommande(autreSecret));

        // Assert
        assertThat(refusee).isEmpty();
        assertThat(cles.charger(locataire, new CleExtractionId(ID)).orElseThrow().usage().derniereUtilisation()).isEmpty();
    }

    @Test
    void doitRefuserUneClePresenteeDansUnAutreTenant() {
        // Arrange
        String cle = emettre(Optional.empty()).cle();
        String inconnue = cle.replace(locataire.valeur().toString(), UUID.randomUUID().toString());

        // Act
        Optional<CleExtractionVerifieeVue> refusee = verification.traiter(new VerifierCleExtractionCommande(inconnue));

        // Assert
        assertThat(refusee).isEmpty();
    }

    @Test
    void doitRefuserUneCleMalFormee() {
        // Act
        Optional<CleExtractionVerifieeVue> refusee = verification.traiter(new VerifierCleExtractionCommande("pci_ext_illisible"));

        // Assert
        assertThat(refusee).isEmpty();
    }

    /** Le dépôt rend la clé lue avant la révocation (lecture concurrente), comme sous Power BI. */
    @Test
    void doitRefuserUneCleRevoqueeEntreSaLectureEtLaConsignation() {
        // Arrange
        String cle = emettre(Optional.empty()).cle();
        CleExtraction lueAvant = cles.charger(locataire, new CleExtractionId(ID)).orElseThrow();
        revocation.traiter(new RevoquerCleExtractionCommande(locataire, ID, ExtractionFabrique.ANALYSTE));
        VerifierCleExtractionGestionnaire concurrente = new VerifierCleExtractionGestionnaire(lectureFigee(lueAvant), SECRETS, horloge);

        // Act
        Optional<CleExtractionVerifieeVue> refusee = concurrente.traiter(new VerifierCleExtractionCommande(cle));

        // Assert
        assertThat(refusee).isEmpty();
        assertThat(cles.charger(locataire, new CleExtractionId(ID)).orElseThrow().usage().revoqueeLe()).isPresent();
    }

    @Test
    void doitRefuserUneRevocationConcurrenteDejaEnregistree() {
        // Arrange
        emettre(Optional.empty());
        CleExtraction lueAvant = cles.charger(locataire, new CleExtractionId(ID)).orElseThrow();
        revocation.traiter(new RevoquerCleExtractionCommande(locataire, ID, ExtractionFabrique.ANALYSTE));
        RevoquerCleExtractionGestionnaire concurrente = new RevoquerCleExtractionGestionnaire(lectureFigee(lueAvant), horloge);

        // Act & Assert
        assertThatThrownBy(() -> concurrente.traiter(new RevoquerCleExtractionCommande(locataire, ID, ExtractionFabrique.ANALYSTE)))
                .isInstanceOf(CleExtractionDejaRevoquee.class);
    }

    @Test
    void doitPlafonnerLesClesActivesDUnePersonne() {
        // Arrange
        EmettreCleExtractionGestionnaire emissions = new EmettreCleExtractionGestionnaire(cles, SECRETS, UUID::randomUUID, horloge);
        atteindreLePlafond(emissions);

        // Act & Assert
        assertThatThrownBy(() -> emissions.traiter(new EmettreCleExtractionCommande(locataire, Optional.of("De trop"), Optional.empty(),
                ExtractionFabrique.ANALYSTE))).isInstanceOf(PlafondClesExtractionAtteint.class);
    }

    private void atteindreLePlafond(EmettreCleExtractionGestionnaire emissions) {
        for (int rang = 0; rang < CleExtraction.ACTIVES_MAXIMALES; rang++) {
            emissions.traiter(new EmettreCleExtractionCommande(locataire, Optional.of("Classeur " + rang), Optional.empty(),
                    ExtractionFabrique.ANALYSTE));
        }
    }

    /** Dépôt qui rend toujours cette lecture de la clé (état antérieur à une écriture concurrente) et écrit dans la doublure partagée. */
    private CleExtractionMemoire lectureFigee(CleExtraction lue) {
        return new CleExtractionMemoire() {
            @Override
            public Optional<CleExtraction> charger(LocataireId tenant, CleExtractionId id) {
                return Optional.of(new CleExtraction(lue.id(), lue.emission(), lue.empreinte(), lue.usage()));
            }

            @Override
            public boolean consignerUtilisation(CleExtraction cle) {
                return cles.consignerUtilisation(cle);
            }

            @Override
            public boolean revoquer(CleExtraction cle) {
                return cles.revoquer(cle);
            }
        };
    }

    @Test
    void doitRefuserUneCleRevoqueeDesLaRequeteSuivante() {
        // Arrange
        String cle = emettre(Optional.empty()).cle();
        revocation.traiter(new RevoquerCleExtractionCommande(locataire, ID, ExtractionFabrique.ANALYSTE));

        // Act
        Optional<CleExtractionVerifieeVue> refusee = verification.traiter(new VerifierCleExtractionCommande(cle));

        // Assert
        assertThat(refusee).isEmpty();
    }

    @Test
    void doitTaireLaCleDUneAutrePersonneALaRevocation() {
        // Arrange
        emettre(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> revocation.traiter(new RevoquerCleExtractionCommande(locataire, ID, ExtractionFabrique.COLLEGUE)))
                .isInstanceOf(CleExtractionIntrouvable.class);
    }

    @Test
    void doitSignalerUneCleAbsenteALaRevocation() {
        // Act & Assert
        assertThatThrownBy(() -> revocation.traiter(new RevoquerCleExtractionCommande(locataire, UUID.randomUUID(),
                ExtractionFabrique.ANALYSTE))).isInstanceOf(CleExtractionIntrouvable.class);
    }

    @Test
    void doitListerLesClesDeLaPersonneAvecLeurEtatAInstantDeLaLecture() {
        // Arrange
        emettre(Optional.of(1));
        horloge.regler(ExtractionFabrique.EMISE.plusSeconds(86_400));

        // Act
        Page<EtatCleExtractionVue> page = liste.traiter(new ListerClesExtractionRequete(locataire, ExtractionFabrique.ANALYSTE,
                new Pagination(1, 20)));

        // Assert
        assertThat(page.elements()).extracting(EtatCleExtractionVue::etat).containsExactly(EtatCle.EXPIREE);
        assertThat(liste.traiter(new ListerClesExtractionRequete(locataire, ExtractionFabrique.COLLEGUE, new Pagination(1, 20))).total())
                .isZero();
    }

    private CleEmiseVue emettre(Optional<Integer> jours) {
        return emission.traiter(new EmettreCleExtractionCommande(locataire, Optional.of("Classeur mensuel"), jours,
                ExtractionFabrique.ANALYSTE));
    }
}
