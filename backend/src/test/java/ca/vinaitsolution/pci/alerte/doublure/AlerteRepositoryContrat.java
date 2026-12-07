package ca.vinaitsolution.pci.alerte.doublure;

import ca.vinaitsolution.pci.alerte.domaine.entite.Alerte;
import ca.vinaitsolution.pci.alerte.domaine.entite.ParametresAlerte;
import ca.vinaitsolution.pci.alerte.domaine.entite.Portage;
import ca.vinaitsolution.pci.alerte.domaine.exception.AlerteIntrouvable;
import ca.vinaitsolution.pci.alerte.domaine.exception.PortageIntrouvable;
import ca.vinaitsolution.pci.alerte.domaine.port.AlerteRepository;
import ca.vinaitsolution.pci.alerte.domaine.port.ParametresAlerteRepository;
import ca.vinaitsolution.pci.alerte.domaine.port.PortageRepository;
import ca.vinaitsolution.pci.alerte.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.MouvementRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.OriginePortage;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Contrat des dépôts du module alerte, exécuté contre la doublure et contre Spring Data JPA / Hibernate (LSP, ADR 0009). */
public interface AlerteRepositoryContrat {

    PortageRepository portages();

    AlerteRepository alertes();

    ParametresAlerteRepository parametres();

    /** Origine relue d'un portage par le moyen de lecture de l'implémentation (vue pour l'adaptateur, mémoire pour la doublure). */
    Optional<OriginePortage> origineRelue(Portage portage);

    @Test
    default void doitRelireUnPortageLeveDansSonTenantSeulement() {
        // Arrange
        Portage portage = AlerteFabrique.portage(new LocataireId(UUID.randomUUID()), new PatientRef(UUID.randomUUID()));
        portages().ajouter(portage);
        portage.lever(AlerteFabrique.levee(LocalDate.parse("2026-10-20")));

        // Act
        portages().mettreAJour(portage);

        // Assert
        assertThat(portages().charger(portage.locataire(), portage.id())).get().usingRecursiveComparison().isEqualTo(portage);
        assertThat(portages().charger(new LocataireId(UUID.randomUUID()), portage.id())).isEmpty();
    }

    @Test
    default void doitNeRendreQueLesPortagesActifsDuJourInclus() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        PatientRef patient = new PatientRef(UUID.randomUUID());
        Portage actif = AlerteFabrique.portage(locataire, patient);
        Portage leve = AlerteFabrique.portage(locataire, patient);
        leve.lever(AlerteFabrique.levee(LocalDate.parse("2026-10-10")));
        portages().ajouter(actif);
        portages().ajouter(leve);
        portages().ajouter(AlerteFabrique.portage(locataire, new PatientRef(UUID.randomUUID())));

        // Act
        List<Portage> leDix = portages().actifsLe(locataire, patient, LocalDate.parse("2026-10-10"));

        // Assert
        assertThat(leDix).hasSize(2);
        assertThat(portages().actifsLe(locataire, patient, LocalDate.parse("2026-10-11"))).extracting(Portage::id)
                .containsExactly(actif.id());
        assertThat(portages().actifsLe(locataire, patient, LocalDate.parse("2026-09-30"))).isEmpty();
    }

    @Test
    default void doitRefuserLaMiseAJourDUnPortageAbsent() {
        // Arrange
        Portage absent = AlerteFabrique.portage(new LocataireId(UUID.randomUUID()), new PatientRef(UUID.randomUUID()));

        // Act & Assert
        assertThatExceptionOfType(PortageIntrouvable.class).isThrownBy(() -> portages().mettreAJour(absent));
    }

    /** ST-54, CA-3 : l'origine annotée survit à la levée du portage (colonnes de alerte.portage, entité gérée champ par champ). */
    @Test
    default void doitConserverLOrigineApresLaLevee() {
        // Arrange
        Portage portage = AlerteFabrique.portage(new LocataireId(UUID.randomUUID()), new PatientRef(UUID.randomUUID()));
        portages().ajouter(portage);
        OriginePortage origine = new OriginePortage(Optional.of("Notes"), Optional.of(LocalDate.parse("2025-03-10")),
                Optional.of("POSITIF"));
        portages().annoter(portage.locataire(), portage.id(), origine);
        portage.lever(AlerteFabrique.levee(LocalDate.parse("2026-10-20")));

        // Act
        portages().mettreAJour(portage);

        // Assert
        assertThat(origineRelue(portage)).contains(origine);
    }

    /** ST-54 : annoter un portage absent du tenant est refusé (introuvable). */
    @Test
    default void doitRefuserLAnnotationDUnPortageAbsent() {
        // Arrange
        Portage absent = AlerteFabrique.portage(new LocataireId(UUID.randomUUID()), new PatientRef(UUID.randomUUID()));

        // Act & Assert
        assertThatExceptionOfType(PortageIntrouvable.class).isThrownBy(() -> portages().annoter(absent.locataire(), absent.id(),
                new OriginePortage(Optional.of("Notes"), Optional.empty(), Optional.empty())));
    }

    @Test
    default void doitRelireUneAlerteAccuseeEtReconnaitreSonMouvement() {
        // Arrange
        Portage portage = AlerteFabrique.portage(new LocataireId(UUID.randomUUID()), new PatientRef(UUID.randomUUID()));
        portages().ajouter(portage);
        MouvementRef mouvement = AlerteFabrique.mouvement(LocalDateTime.parse("2026-11-02T08:30"));
        Alerte alerte = AlerteFabrique.alerte(portage, mouvement);
        alertes().ajouter(alerte);
        alerte.accuser(AlerteFabrique.CONSEILLERE);

        // Act
        alertes().mettreAJour(alerte);

        // Assert
        assertThat(alertes().charger(portage.locataire(), alerte.id())).get().usingRecursiveComparison().isEqualTo(alerte);
        assertThat(alertes().existe(portage.locataire(), portage.id(), mouvement)).isTrue();
        assertThat(alertes().existe(portage.locataire(), portage.id(), AlerteFabrique.mouvement(mouvement.moment()))).isFalse();
        assertThat(alertes().charger(new LocataireId(UUID.randomUUID()), alerte.id())).isEmpty();
    }

    @Test
    default void doitRefuserLaMiseAJourDUneAlerteAbsente() {
        // Arrange
        Portage portage = AlerteFabrique.portage(new LocataireId(UUID.randomUUID()), new PatientRef(UUID.randomUUID()));
        Alerte absente = AlerteFabrique.alerte(portage, AlerteFabrique.mouvement(LocalDateTime.parse("2026-11-02T08:30")));

        // Act & Assert
        assertThatExceptionOfType(AlerteIntrouvable.class).isThrownBy(() -> alertes().mettreAJour(absente));
    }

    @Test
    default void doitRemplacerLaDesignationDuTenantSeulement() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        ParametresAlerte courants = ParametresAlerte.initiaux(locataire);
        parametres().enregistrer(courants);
        courants.designer(new ParametresAlerte.Designation(Optional.of(new CatalogueRef(UUID.randomUUID())), Optional.empty()));

        // Act
        parametres().enregistrer(courants);

        // Assert
        assertThat(parametres().charger(locataire)).usingRecursiveComparison().isEqualTo(courants);
        assertThat(parametres().charger(new LocataireId(UUID.randomUUID())).designation())
                .isEqualTo(ParametresAlerte.Designation.AUCUNE);
    }
}
