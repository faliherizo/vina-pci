package ca.vinaitsolution.pci.surveillance.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.domaine.entite.CasCandidat;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Definition;
import ca.vinaitsolution.pci.surveillance.domaine.entite.ParametresSurveillance;
import ca.vinaitsolution.pci.surveillance.domaine.exception.CodeDefinitionDejaUtilise;
import ca.vinaitsolution.pci.surveillance.domaine.port.CasRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.DefinitionRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Evaluation;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ResultatRef;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Contrat des dépôts de la surveillance, exécuté contre la doublure et contre Spring Data JPA / Hibernate (LSP, ADR 0009). */
public interface SurveillanceRepositoryContrat {

    DefinitionRepository definitions();

    ParametresSurveillanceRepository parametres();

    CasRepository cas();

    @Test
    default void doitRelireUneDefinitionEtSesVersionsDansSonTenantSeulement() {
        // Arrange
        Definition definition = SurveillanceFabrique.publiee(new LocataireId(UUID.randomUUID()), "sarm-48h",
                LocalDate.parse("2026-01-01"));
        definition.rediger(SurveillanceFabrique.sarmEnHemocultureApres48h(), SurveillanceFabrique.APPROBATRICE);
        definitions().ajouter(definition);

        // Act
        Optional<Definition> relue = definitions().charger(definition.locataire(), definition.id());

        // Assert
        assertThat(relue).get().usingRecursiveComparison().isEqualTo(definition);
        assertThat(definitions().charger(new LocataireId(UUID.randomUUID()), definition.id())).isEmpty();
    }

    @Test
    default void doitRefuserUnCodeDejaUtiliseDansLeTenant() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        definitions().ajouter(SurveillanceFabrique.definition(locataire, "erv"));
        Definition doublon = SurveillanceFabrique.definition(locataire, "erv");

        // Act & Assert
        assertThatExceptionOfType(CodeDefinitionDejaUtilise.class).isThrownBy(() -> definitions().ajouter(doublon));
    }

    @Test
    default void doitNeRendreQueLesDefinitionsPubliees() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Definition brouillon = SurveillanceFabrique.definition(locataire, "brouillon");
        brouillon.rediger(SurveillanceFabrique.sarmEnHemocultureApres48h(), SurveillanceFabrique.AUTEURE);
        definitions().ajouter(brouillon);
        Definition publiee = SurveillanceFabrique.definition(locataire, "publiee");
        definitions().ajouter(publiee);
        publiee.rediger(SurveillanceFabrique.sarmEnHemocultureApres48h(), SurveillanceFabrique.AUTEURE);
        publiee.publier(LocalDate.parse("2026-01-01"), SurveillanceFabrique.APPROBATRICE);
        definitions().mettreAJour(publiee);

        // Act
        List<Definition> publiees = definitions().publiees(locataire);

        // Assert
        assertThat(publiees).extracting(definition -> definition.identite().code().valeur()).containsExactly("publiee");
        assertThat(definitions().publiees(new LocataireId(UUID.randomUUID()))).isEmpty();
    }

    @Test
    default void doitRemplacerLaDesignationDuTenantSeulement() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        ParametresSurveillance courants = ParametresSurveillance.initiaux(locataire);
        courants.designer(Optional.of(new CatalogueRef(UUID.randomUUID())));
        parametres().enregistrer(courants);
        courants.designer(Optional.of(new CatalogueRef(UUID.randomUUID())));

        // Act
        parametres().enregistrer(courants);

        // Assert
        assertThat(parametres().charger(locataire)).usingRecursiveComparison().isEqualTo(courants);
        assertThat(parametres().charger(new LocataireId(UUID.randomUUID())).programmes()).isEmpty();
    }

    @Test
    default void doitSavoirQuUnCasExistePourLeResultatEtLaDefinition() {
        // Arrange
        Definition definition = SurveillanceFabrique.publiee(new LocataireId(UUID.randomUUID()), "sarm",
                LocalDate.parse("2026-01-01"));
        definitions().ajouter(definition);
        ResultatRef resultat = new ResultatRef(UUID.randomUUID());
        cas().ajouter(new CasCandidat(new CasId(UUID.randomUUID()), definition.locataire(), new CasCandidat.Sujet(
                new PatientRef(UUID.randomUUID()), Optional.of(new InstallationRef(UUID.randomUUID()))),
                new Evaluation.Application(definition.id(), 1, resultat), Instant.parse("2026-03-02T13:00:00Z")));

        // Act
        boolean existe = cas().existe(definition.locataire(), definition.id(), resultat);

        // Assert
        assertThat(existe).isTrue();
        assertThat(cas().existe(definition.locataire(), definition.id(), new ResultatRef(UUID.randomUUID()))).isFalse();
        assertThat(cas().existe(new LocataireId(UUID.randomUUID()), definition.id(), resultat)).isFalse();
    }
}
