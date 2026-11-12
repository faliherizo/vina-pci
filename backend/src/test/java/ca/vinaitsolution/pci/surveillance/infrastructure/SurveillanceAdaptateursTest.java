package ca.vinaitsolution.pci.surveillance.infrastructure;

import ca.vinaitsolution.pci.surveillance.domaine.port.CasRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.DefinitionRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;
import ca.vinaitsolution.pci.surveillance.doublure.SurveillanceRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.port.SurveillanceLecture;
import ca.vinaitsolution.pci.surveillance.application.vue.CasVue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat de la surveillance contre Spring Data JPA / Hibernate et PostgreSQL réel (ADR 0009). */
class SurveillanceAdaptateursTest extends IntegrationPostgres implements SurveillanceRepositoryContrat {

    @Autowired
    private DefinitionRepository definitions;

    @Autowired
    private ParametresSurveillanceRepository parametres;

    @Autowired
    private CasRepository cas;

    @Override
    public DefinitionRepository definitions() {
        return definitions;
    }

    @Override
    public ParametresSurveillanceRepository parametres() {
        return parametres;
    }

    @Override
    public CasRepository cas() {
        return cas;
    }

    @Autowired
    private SurveillanceLecture lecture;

    @Test
    void doitNeRienListerPourUnePorteeSansInstallation() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());

        // Act
        Page<CasVue> page = lecture.cas(locataire, Optional.of(Set.of()), new Pagination(1, 20));

        // Assert
        assertThat(page.elements()).isEmpty();
        assertThat(page.total()).isZero();
    }
}
