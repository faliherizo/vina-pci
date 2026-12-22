package ca.vinaitsolution.pci.configuration.infrastructure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.configuration.application.port.RepertoireFormulaires;
import ca.vinaitsolution.pci.configuration.application.vue.FormulairePublieVue;
import ca.vinaitsolution.pci.configuration.domaine.entite.Formulaire;
import ca.vinaitsolution.pci.configuration.domaine.port.FormulaireRepository;
import ca.vinaitsolution.pci.configuration.doublure.FormulaireFabrique;
import ca.vinaitsolution.pci.configuration.doublure.FormulaireRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat des formulaires contre Spring Data JPA et PostgreSQL ; port publié aux événements (MT-06 b). */
class FormulaireRepositoryAdaptateurTest extends IntegrationPostgres implements FormulaireRepositoryContrat {

    @Autowired
    private FormulaireRepository formulaires;

    @Autowired
    private RepertoireFormulaires repertoire;

    @Override
    public FormulaireRepository formulaires() {
        return formulaires;
    }

    @Test
    void doitPublierLaDerniereVersionPubliee() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Formulaire publie = FormulaireFabrique.publie(locataire, "publie");
        formulaires.ajouter(publie);
        Formulaire brouillon = FormulaireFabrique.formulaire(locataire, "brouillon");
        formulaires.ajouter(brouillon);

        // Act
        List<FormulairePublieVue> publies = repertoire.publies(locataire);

        // Assert
        assertThat(publies).singleElement().satisfies(vue -> {
            assertThat(vue.code()).isEqualTo("publie");
            assertThat(vue.version()).isEqualTo(1);
            assertThat(vue.champs()).hasSize(5);
        });
        assertThat(repertoire.publie(locataire, publie.id().valeur().toString())).isPresent();
        assertThat(repertoire.version(locataire, publie.id().valeur().toString(), 1)).isPresent();
        assertThat(repertoire.version(locataire, publie.id().valeur().toString(), 2)).isEmpty();
        assertThat(repertoire.version(locataire, brouillon.id().valeur().toString(), 1)).isEmpty();
    }

    @Test
    void doitIgnorerUnIdentifiantMalFormeOuInconnu() {
        // Act
        Optional<FormulairePublieVue> malForme = repertoire.publie(new LocataireId(UUID.randomUUID()), "pas-un-uuid");

        // Assert
        assertThat(malForme).isEmpty();
        assertThat(repertoire.version(new LocataireId(UUID.randomUUID()), UUID.randomUUID().toString(), 1)).isEmpty();
    }
}
