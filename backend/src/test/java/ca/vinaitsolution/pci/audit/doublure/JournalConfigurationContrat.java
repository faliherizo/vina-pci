package ca.vinaitsolution.pci.audit.doublure;

import ca.vinaitsolution.pci.audit.application.critere.CriteresJournal;
import ca.vinaitsolution.pci.audit.application.port.JournalConfigurationLecture;
import ca.vinaitsolution.pci.audit.application.vue.EntreeJournalVue;
import ca.vinaitsolution.pci.audit.domaine.entite.EntreeJournalConfiguration;
import ca.vinaitsolution.pci.audit.domaine.port.JournalConfigurationRepository;
import ca.vinaitsolution.pci.audit.domaine.valeur.DomaineConfiguration;
import ca.vinaitsolution.pci.audit.domaine.valeur.Modification;
import ca.vinaitsolution.pci.audit.domaine.valeur.TeteChaine;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contrat du journal de configuration, exécuté contre la doublure et contre PostgreSQL (LSP, ADR 0009). Chaque scénario écrit
 * dans {@link #ecrire} (la transaction de la commande journalisée en production).
 */
public interface JournalConfigurationContrat {

    JournalConfigurationRepository journal();

    JournalConfigurationLecture lecture();

    /** Exécute l'écriture dans une transaction (aucune pour la doublure). */
    void ecrire(Runnable ecriture);

    private EntreeJournalConfiguration ajouter(LocataireId locataire, String domaine, String objet) {
        return ajouter(locataire, "admin-1", domaine, objet);
    }

    private EntreeJournalConfiguration ajouter(LocataireId locataire, String acteur, String domaine, String objet) {
        EntreeJournalConfiguration[] ajoutee = new EntreeJournalConfiguration[1];
        ecrire(() -> {
            TeteChaine tete = journal().verrouillerTete(locataire);
            String famille = domaine.substring(0, domaine.lastIndexOf('.'));
            int version = journal().derniereVersion(locataire, famille, objet) + 1;
            ajoutee[0] = JournalFabrique.entree(locataire, tete, new Modification(acteur, new DomaineConfiguration(domaine), objet,
                    new TreeMap<>(Map.of("code", "c" + version, "libelles.fr-CA", "Libellé"))), version);
            journal().ajouter(ajoutee[0]);
        });
        return ajoutee[0];
    }

    @Test
    default void doitChainerLesEntreesDuTenantEtVersionnerChaqueObjet() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        ajouter(locataire, "referentiel.catalogue.creer", "c-1");
        ajouter(locataire, "referentiel.valeur.creer", "v-1");

        // Act
        EntreeJournalConfiguration troisieme = ajouter(locataire, "referentiel.catalogue.modifier", "c-1");

        // Assert
        assertThat(troisieme.rang()).isEqualTo(3);
        assertThat(troisieme.version()).isEqualTo(2);
        Page<EntreeJournalVue> chaine = lecture().chaine(locataire, new Pagination(1, 10));
        assertThat(chaine.elements()).extracting(EntreeJournalVue::rang).containsExactly(1L, 2L, 3L);
        assertThat(chaine.elements().get(2).chainage().precedente()).isEqualTo(chaine.elements().get(1).chainage().empreinte());
        assertThat(chaine.elements().get(0).contenu()).containsEntry("libelles.fr-CA", "Libellé");
        assertThat(lecture().chaine(new LocataireId(UUID.randomUUID()), new Pagination(1, 10)).total()).isZero();
    }

    @Test
    default void doitFiltrerParFamilleObjetActeurEtPeriode() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        ajouter(locataire, "referentiel.catalogue.creer", "c-1");
        ajouter(locataire, "referentiel.valeur.creer", "v-1");
        ajouter(locataire, "analytique.indicateur.creer", "i-1");
        LocalDate jour = LocalDate.parse("2026-11-12");

        // Act
        Page<EntreeJournalVue> referentiel = lecture().lister(locataire, new CriteresJournal(Optional.of("referentiel"), Optional.empty(),
                Optional.of("admin-1"), Optional.of(jour), Optional.of(jour)), new Pagination(1, 10));

        // Assert
        assertThat(referentiel.elements()).extracting(EntreeJournalVue::domaine)
                .containsExactly("referentiel.valeur.creer", "referentiel.catalogue.creer");
        assertThat(lecture().lister(locataire, new CriteresJournal(Optional.of("referentiel.catalogue"), Optional.of("c-1"), Optional.empty(),
                Optional.empty(), Optional.empty()), new Pagination(1, 10)).total()).isEqualTo(1);
        assertThat(lecture().lister(locataire, new CriteresJournal(Optional.of("referentiel.cat"), Optional.empty(), Optional.of("autre"),
                Optional.of(jour.plusDays(1)), Optional.empty()), new Pagination(1, 10)).total()).isZero();
        assertThat(lecture().lister(locataire, CriteresJournal.AUCUN, new Pagination(2, 2)).elements()).singleElement()
                .extracting(EntreeJournalVue::rang).isEqualTo(1L);
    }

    @Test
    default void doitFiltrerParObjetSeul() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        ajouter(locataire, "referentiel.catalogue.creer", "c-1");
        ajouter(locataire, "referentiel.catalogue.creer", "c-2");

        // Act
        Page<EntreeJournalVue> lues = lecture().lister(locataire, new CriteresJournal(Optional.empty(), Optional.of("c-2"), Optional.empty(),
                Optional.empty(), Optional.empty()), new Pagination(1, 10));

        // Assert
        assertThat(lues.elements()).extracting(EntreeJournalVue::objet).containsExactly("c-2");
    }

    @Test
    default void doitFiltrerParActeurSeul() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        ajouter(locataire, "admin-1", "referentiel.catalogue.creer", "c-1");
        ajouter(locataire, "admin-2", "referentiel.catalogue.creer", "c-2");

        // Act
        Page<EntreeJournalVue> lues = lecture().lister(locataire, new CriteresJournal(Optional.empty(), Optional.empty(), Optional.of("admin-2"),
                Optional.empty(), Optional.empty()), new Pagination(1, 10));

        // Assert
        assertThat(lues.elements()).extracting(EntreeJournalVue::acteur).containsExactly("admin-2");
    }

    @Test
    default void doitExclureLesEntreesAnterieuresAuDebut() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        ajouter(locataire, "referentiel.catalogue.creer", "c-1");

        // Act
        Page<EntreeJournalVue> lues = lecture().lister(locataire, new CriteresJournal(Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.of(LocalDate.parse("2026-11-13")), Optional.empty()), new Pagination(1, 10));

        // Assert
        assertThat(lues.total()).isZero();
    }

    @Test
    default void doitExclureLesEntreesPosterieuresALaFin() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        ajouter(locataire, "referentiel.catalogue.creer", "c-1");

        // Act
        Page<EntreeJournalVue> lues = lecture().lister(locataire, new CriteresJournal(Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.of(LocalDate.parse("2026-11-11"))), new Pagination(1, 10));

        // Assert
        assertThat(lues.total()).isZero();
    }

    @Test
    default void doitLireLesVersionsDUnObjet() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        ajouter(locataire, "analytique.indicateur.creer", "i-1");
        ajouter(locataire, "analytique.indicateur.reviser", "i-1");

        // Act
        Page<EntreeJournalVue> versions = lecture().versions(locataire, "analytique.indicateur", "i-1", new Pagination(1, 10));

        // Assert
        assertThat(versions.elements()).extracting(EntreeJournalVue::version).containsExactly(2, 1);
        assertThat(lecture().version(locataire, "analytique.indicateur", "i-1", 1)).get().extracting(EntreeJournalVue::domaine)
                .isEqualTo("analytique.indicateur.creer");
        assertThat(lecture().version(locataire, "analytique.indicateur", "i-1", 3)).isEmpty();
    }
}
