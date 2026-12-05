package ca.vinaitsolution.pci.exposition.application;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.commande.RecevoirActesCommande;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.ChirurgiensGestionnaire;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.DeclarerExpositionGestionnaire;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.RecevoirActesGestionnaire;
import ca.vinaitsolution.pci.exposition.application.vue.ActesRecusVue;
import ca.vinaitsolution.pci.exposition.domaine.entite.Exposition;
import ca.vinaitsolution.pci.exposition.domaine.entite.ParametresExposition;
import ca.vinaitsolution.pci.exposition.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Denombrements;
import ca.vinaitsolution.pci.exposition.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PrecisionsIntervention;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Provenance;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Signature;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.exposition.doublure.ExpositionMemoire;
import ca.vinaitsolution.pci.patient.doublure.CataloguesPatientFixes;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * ST-46 (réponses C-52 et C-79, ADR 0051) : chaque acte reçu devient une exposition du type que la correspondance du tenant désigne,
 * signée par l'interface ; le chirurgien est traduit de même. Sans effet : aucun catalogue désigné, acte futur, sans correspondance en
 * vigueur, ou déjà reçu.
 */
class ReceptionActesTest {

    private static final String SOURCE = "GIC";
    private static final Instant MAINTENANT = Instant.parse("2026-11-03T13:00:00Z");
    private static final LocalDate AUJOURDHUI = LocalDate.parse("2026-11-03");
    private static final LocalDateTime MATIN = LocalDateTime.parse("2026-11-02T08:30");
    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final UUID patient = UUID.randomUUID();
    private final UUID installation = UUID.randomUUID();
    private final ExpositionMemoire memoire = new ExpositionMemoire();
    private final CataloguesPatientFixes referentiel = new CataloguesPatientFixes();
    private final RecevoirActesGestionnaire reception = new RecevoirActesGestionnaire(memoire, memoire,
            new RecevoirActesGestionnaire.Correspondances(referentiel, new ChirurgiensGestionnaire(referentiel, referentiel)),
            new DeclarerExpositionGestionnaire.Services(UUID::randomUUID, horloge()));

    @Test
    void doitCreerUneExpositionSigneeParLInterfaceAvecLeChirurgienSansTypeDeChirurgie() {
        // Arrange
        UUID intervention = typeEnCorrespondance("1VA53LA", true);
        UUID chirurgiens = designerLesChirurgiens();
        referentiel.correspondance(chirurgiens, SOURCE, "CH-12", referentiel.valeur(chirurgiens, "C100", "Dre Roy", true));

        // Act
        int creees = reception.traiter(commande(new ActesRecusVue.Acte("1VA53LA", MATIN, Optional.of("CH-12"))));

        // Assert
        assertThat(creees).isEqualTo(1);
        assertThat(memoire.toutes()).singleElement().satisfies(exposition -> {
            assertThat(exposition.locataire()).isEqualTo(locataire);
            assertThat(exposition.declaration()).isEqualTo(new Exposition.Declaration(new PatientRef(patient), new ValeurRef(intervention),
                    new InstallationRef(installation), MATIN, new Exposition.Origine(Provenance.INTERFACE,
                    new Signature(new Acteur("hl7:GIC"), MAINTENANT))));
            assertThat(exposition.precisions()).isEqualTo(new PrecisionsIntervention(
                    Optional.of(new PrecisionsIntervention.Chirurgien("C100")), Optional.empty()));
        });
    }

    @Test
    void doitNeRienCreerSansCatalogueDesTypesDesigne() {
        // Act
        int creees = reception.traiter(commande(new ActesRecusVue.Acte("1VA53LA", MATIN, Optional.empty())));

        // Assert
        assertThat(creees).isZero();
        assertThat(memoire.toutes()).isEmpty();
    }

    @Test
    void doitIgnorerUnActeSansCorrespondance() {
        // Arrange
        typeEnCorrespondance("1VA53LA", true);

        // Act
        int creees = reception.traiter(commande(new ActesRecusVue.Acte("INCONNU", MATIN, Optional.empty())));

        // Assert
        assertThat(creees).isZero();
        assertThat(memoire.toutes()).isEmpty();
    }

    @Test
    void doitIgnorerUnActeDontLaValeurNEstPlusEnVigueur() {
        // Arrange
        typeEnCorrespondance("RETIRE", false);

        // Act
        int creees = reception.traiter(commande(new ActesRecusVue.Acte("RETIRE", MATIN, Optional.empty())));

        // Assert
        assertThat(creees).isZero();
        assertThat(memoire.toutes()).isEmpty();
    }

    @Test
    void doitIgnorerUnActeDateDApresAujourdhui() {
        // Arrange
        typeEnCorrespondance("1VA53LA", true);

        // Act
        int creees = reception.traiter(commande(new ActesRecusVue.Acte("1VA53LA", LocalDateTime.parse("2026-11-04T00:00"), Optional.empty()),
                new ActesRecusVue.Acte("1VA53LA", LocalDateTime.parse("2026-11-03T23:59"), Optional.empty())));

        // Assert
        assertThat(creees).isEqualTo(1);
        assertThat(memoire.toutes()).extracting(exposition -> exposition.declaration().debut())
                .containsExactly(LocalDateTime.parse("2026-11-03T23:59"));
    }

    @Test
    void doitIgnorerUnActeDejaRecu() {
        // Arrange
        typeEnCorrespondance("1VA53LA", true);
        reception.traiter(commande(new ActesRecusVue.Acte("1VA53LA", MATIN, Optional.empty())));

        // Act
        int creees = reception.traiter(commande(new ActesRecusVue.Acte("1VA53LA", MATIN, Optional.empty())));

        // Assert
        assertThat(creees).isZero();
        assertThat(memoire.toutes()).hasSize(1);
    }

    @Test
    void doitLaisserNonPreciseUnChirurgienDontLaValeurEstRetiree() {
        // Arrange
        typeEnCorrespondance("1VA53LA", true);
        UUID chirurgiens = designerLesChirurgiens();
        referentiel.correspondance(chirurgiens, SOURCE, "CH-PARTI", referentiel.valeur(chirurgiens, "C900", "Dr Parti", false));

        // Act
        reception.traiter(commande(new ActesRecusVue.Acte("1VA53LA", MATIN, Optional.of("CH-PARTI"))));

        // Assert
        assertThat(memoire.toutes()).extracting(Exposition::precisions).containsExactly(PrecisionsIntervention.AUCUNE);
    }

    @Test
    void doitLaisserNonPreciseUnChirurgienSansCorrespondance() {
        // Arrange
        typeEnCorrespondance("1VA53LA", true);
        designerLesChirurgiens();

        // Act
        reception.traiter(commande(new ActesRecusVue.Acte("1VA53LA", MATIN, Optional.of("CH-INCONNU"))));

        // Assert
        assertThat(memoire.toutes()).extracting(Exposition::precisions).containsExactly(PrecisionsIntervention.AUCUNE);
    }

    @Test
    void doitLaisserLeChirurgienNonPreciseSansCatalogueDesChirurgiensDesigne() {
        // Arrange
        typeEnCorrespondance("1VA53LA", true);

        // Act
        reception.traiter(commande(new ActesRecusVue.Acte("1VA53LA", MATIN, Optional.of("CH-12"))));

        // Assert
        assertThat(memoire.toutes()).extracting(Exposition::precisions).containsExactly(
                PrecisionsIntervention.AUCUNE);
    }

    private UUID designerLesChirurgiens() {
        UUID chirurgiens = referentiel.catalogue("chirurgiens");
        referentiel.designer(ChirurgiensGestionnaire.ROLE, chirurgiens);
        return chirurgiens;
    }

    private UUID typeEnCorrespondance(String code, boolean estEnVigueur) {
        UUID types = referentiel.catalogue("types-exposition");
        memoire.enregistrer(new ParametresExposition(locataire, Optional.of(new CatalogueRef(types)), Denombrements.AUCUN));
        UUID valeur = referentiel.valeur(types, "INTERVENTION", estEnVigueur);
        referentiel.correspondance(types, SOURCE, code, valeur);
        return valeur;
    }

    private RecevoirActesCommande commande(ActesRecusVue.Acte... actes) {
        return new RecevoirActesCommande(locataire, new ActesRecusVue(patient, installation, SOURCE, List.of(actes)));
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
