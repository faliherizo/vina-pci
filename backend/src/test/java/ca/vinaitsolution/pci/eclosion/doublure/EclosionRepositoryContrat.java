package ca.vinaitsolution.pci.eclosion.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.domaine.entite.Eclosion;
import ca.vinaitsolution.pci.eclosion.domaine.entite.ParametresEclosion;
import ca.vinaitsolution.pci.eclosion.domaine.exception.EclosionIntrouvable;
import ca.vinaitsolution.pci.eclosion.domaine.exception.EclosionModifieeEntreTemps;
import ca.vinaitsolution.pci.eclosion.domaine.exception.NumeroDejaUtilise;
import ca.vinaitsolution.pci.eclosion.domaine.port.EclosionRepository;
import ca.vinaitsolution.pci.eclosion.domaine.port.ParametresEclosionRepository;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CasRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Cloture;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.EclosionId;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.NumeroEclosion;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Rattachement;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.RegleSignal;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.ReglesSignal;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Signature;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Contrat des dépôts du module eclosion, exécuté contre la doublure et contre Spring Data JPA / Hibernate (LSP, ADR 0009). */
public interface EclosionRepositoryContrat {

    EclosionRepository eclosions();

    ParametresEclosionRepository parametres();

    @Test
    default void doitRelireUneEclosionSuivieDansSonTenantSeulement() {
        // Arrange
        Eclosion eclosion = EclosionFabrique.eclosion(new LocataireId(UUID.randomUUID()));
        eclosions().ajouter(eclosion);
        Eclosion suivie = eclosions().charger(eclosion.locataire(), eclosion.id()).orElseThrow();
        suivie.ajuster(new Eclosion.Perimetre(Set.of(EclosionFabrique.HULL, EclosionFabrique.GATINEAU), Set.of()));
        suivie.rattacher(rattachement(1));
        suivie.rattacher(rattachement(2));
        suivie.cloturer(new Cloture(LocalDate.parse("2026-03-10"), EclosionFabrique.CONSEILLERE), Optional.empty());

        // Act
        eclosions().mettreAJour(suivie);

        // Assert
        assertThat(eclosions().charger(eclosion.locataire(), eclosion.id())).get().usingRecursiveComparison()
                .ignoringFields("versionLue").isEqualTo(suivie);
        assertThat(eclosions().charger(new LocataireId(UUID.randomUUID()), eclosion.id())).isEmpty();
    }

    @Test
    default void doitRefuserUnNumeroDejaUtiliseDansLeTenant() {
        // Arrange
        Eclosion premiere = EclosionFabrique.eclosion(new LocataireId(UUID.randomUUID()));
        eclosions().ajouter(premiere);
        Eclosion homonyme = new Eclosion(new Eclosion.Identite(new EclosionId(UUID.randomUUID()), premiere.locataire()),
                premiere.ouverture(), premiere.perimetre(), Eclosion.Suivi.INITIAL);

        // Act & Assert
        assertThatExceptionOfType(NumeroDejaUtilise.class).isThrownBy(() -> eclosions().ajouter(homonyme));
    }

    @Test
    default void doitSavoirSiUnNumeroEstUtiliseDansLeTenant() {
        // Arrange
        Eclosion eclosion = EclosionFabrique.eclosion(new LocataireId(UUID.randomUUID()));
        eclosions().ajouter(eclosion);

        // Act
        boolean estUtilise = eclosions().numeroUtilise(eclosion.locataire(), eclosion.ouverture().numero());

        // Assert
        assertThat(estUtilise).isTrue();
        assertThat(eclosions().numeroUtilise(new LocataireId(UUID.randomUUID()), eclosion.ouverture().numero())).isFalse();
    }

    /** ST-50, R-10 : une éclosion reprise se relit avec son système source, sa clôture historique et sa version 0. */
    @Test
    default void doitRelireUneEclosionRepriseAvecSonOrigine() {
        // Arrange
        Eclosion reprise = EclosionFabrique.reprise(new LocataireId(UUID.randomUUID()), Optional.of(LocalDate.parse("2026-03-10")));

        // Act
        eclosions().ajouter(reprise);

        // Assert
        assertThat(eclosions().charger(reprise.locataire(), reprise.id())).get().usingRecursiveComparison().isEqualTo(reprise);
    }

    /** ST-50, R-7 : le doublon d'une reprise est une éclosion du tenant du même numéro et du même début, reprise ou saisie. */
    @Test
    default void doitReconnaitreUneEclosionDuMemeNumeroEtDuMemeDebut() {
        // Arrange
        Eclosion eclosion = EclosionFabrique.eclosion(new LocataireId(UUID.randomUUID()));
        eclosions().ajouter(eclosion);
        Eclosion.Ouverture ouverture = eclosion.ouverture();

        // Act
        boolean existe = eclosions().existe(eclosion.locataire(), ouverture.numero(), ouverture.debut());

        // Assert
        assertThat(existe).isTrue();
    }

    /** ST-50, R-7 : le même numéro avec un autre début n'est pas un doublon (la ligne sera rejetée, numéro déjà pris). */
    @Test
    default void doitNePasReconnaitreLeMemeNumeroAUnAutreDebut() {
        // Arrange
        Eclosion eclosion = EclosionFabrique.eclosion(new LocataireId(UUID.randomUUID()));
        eclosions().ajouter(eclosion);
        LocalDate autreDebut = eclosion.ouverture().debut().plusDays(1);

        // Act
        boolean existe = eclosions().existe(eclosion.locataire(), eclosion.ouverture().numero(), autreDebut);

        // Assert
        assertThat(existe).isFalse();
    }

    @Test
    default void doitNePasReconnaitreUnAutreNumeroAuMemeDebut() {
        // Arrange
        Eclosion eclosion = EclosionFabrique.eclosion(new LocataireId(UUID.randomUUID()));
        eclosions().ajouter(eclosion);
        NumeroEclosion autreNumero = new NumeroEclosion("AUTRE-1");

        // Act
        boolean existe = eclosions().existe(eclosion.locataire(), autreNumero, eclosion.ouverture().debut());

        // Assert
        assertThat(existe).isFalse();
    }

    /** Isolation : la même éclosion d'un autre tenant n'est jamais un doublon. */
    @Test
    default void doitNePasReconnaitreLEclosionDUnAutreTenant() {
        // Arrange
        Eclosion eclosion = EclosionFabrique.eclosion(new LocataireId(UUID.randomUUID()));
        eclosions().ajouter(eclosion);
        LocataireId autreTenant = new LocataireId(UUID.randomUUID());

        // Act
        boolean existe = eclosions().existe(autreTenant, eclosion.ouverture().numero(), eclosion.ouverture().debut());

        // Assert
        assertThat(existe).isFalse();
    }

    @Test
    default void doitRefuserUneEcritureConcurrente() {
        // Arrange
        Eclosion eclosion = EclosionFabrique.eclosion(new LocataireId(UUID.randomUUID()));
        eclosions().ajouter(eclosion);
        Eclosion premiere = eclosions().charger(eclosion.locataire(), eclosion.id()).orElseThrow();
        Eclosion seconde = eclosions().charger(eclosion.locataire(), eclosion.id()).orElseThrow();
        premiere.rattacher(rattachement(1));
        seconde.rattacher(rattachement(2));
        eclosions().mettreAJour(premiere);

        // Act & Assert
        assertThatExceptionOfType(EclosionModifieeEntreTemps.class).isThrownBy(() -> eclosions().mettreAJour(seconde));
    }

    @Test
    default void doitRefuserLaMiseAJourDUneEclosionAbsente() {
        // Arrange
        Eclosion absente = EclosionFabrique.eclosion(new LocataireId(UUID.randomUUID()));

        // Act & Assert
        assertThatExceptionOfType(EclosionIntrouvable.class).isThrownBy(() -> eclosions().mettreAJour(absente));
    }

    @Test
    default void doitReconnaitreLesCasDejaRattachesDuTenant() {
        // Arrange
        Eclosion eclosion = EclosionFabrique.eclosion(new LocataireId(UUID.randomUUID()));
        Rattachement rattachement = rattachement(1);
        eclosion.rattacher(rattachement);
        eclosions().ajouter(eclosion);
        CasRef libre = new CasRef(UUID.randomUUID());

        // Act
        Set<CasRef> rattaches = eclosions().rattaches(eclosion.locataire(), Set.of(rattachement.cas(), libre));

        // Assert
        assertThat(rattaches).containsExactly(rattachement.cas());
        assertThat(eclosions().rattaches(eclosion.locataire(), Set.of())).isEmpty();
        assertThat(eclosions().rattaches(new LocataireId(UUID.randomUUID()), Set.of(rattachement.cas()))).isEmpty();
    }

    @Test
    default void doitRemplacerLesParametresDuTenantSeulement() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        ParametresEclosion courants = ParametresEclosion.initiaux(locataire);
        parametres().enregistrer(courants);
        courants.designer(new ParametresEclosion.Designation(Optional.of(new CatalogueRef(UUID.randomUUID())), Optional.empty(),
                Optional.of(new CatalogueRef(UUID.randomUUID())), Optional.of(new CatalogueRef(UUID.randomUUID()))));
        courants.definir(new ReglesSignal(List.of(new RegleSignal(EclosionFabrique.GASTRO, 3, 2))));

        // Act
        parametres().enregistrer(courants);

        // Assert
        assertThat(parametres().charger(locataire)).usingRecursiveComparison().isEqualTo(courants);
        assertThat(parametres().charger(new LocataireId(UUID.randomUUID())).designation())
                .isEqualTo(ParametresEclosion.Designation.AUCUNE);
    }

    private static Rattachement rattachement(int rang) {
        return new Rattachement(new CasRef(UUID.randomUUID()), "Justification " + rang,
                new Signature(new Acteur("conseillere-" + rang), EclosionFabrique.MAINTENANT.plusSeconds(rang)));
    }
}
