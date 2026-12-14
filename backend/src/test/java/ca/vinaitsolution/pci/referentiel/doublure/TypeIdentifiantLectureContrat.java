package ca.vinaitsolution.pci.referentiel.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.referentiel.application.port.TypeIdentifiantLecture;
import ca.vinaitsolution.pci.referentiel.application.vue.TypeIdentifiantVue;
import ca.vinaitsolution.pci.referentiel.domaine.entite.TypeIdentifiant;
import ca.vinaitsolution.pci.referentiel.domaine.port.TypeIdentifiantRepository;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.Justification;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contrat du port de lecture des types d'identifiant (ST-70 c), exécuté contre PostgreSQL et SQL Server : tri par code, filtre des
 * types actifs, lecture par code et par identifiant, rien d'un autre tenant.
 */
public interface TypeIdentifiantLectureContrat {

    TypeIdentifiantLecture lecture();

    TypeIdentifiantRepository repository();

    @Test
    default void doitListerTousLesTypesDuTenantParCode() {
        // Arrange
        LocataireId locataire = typesNasInactifEtNamActif();

        // Act
        List<TypeIdentifiantVue> lus = lecture().lister(locataire, false);

        // Assert
        assertThat(lus).extracting(TypeIdentifiantVue::code).containsExactly("NAM", "NAS");
        assertThat(lus).extracting(TypeIdentifiantVue::estActif).containsExactly(true, false);
    }

    @Test
    default void doitNeListerQueLesTypesActifs() {
        // Arrange
        LocataireId locataire = typesNasInactifEtNamActif();

        // Act
        List<TypeIdentifiantVue> lus = lecture().lister(locataire, true);

        // Assert
        assertThat(lus).extracting(TypeIdentifiantVue::code).containsExactly("NAM");
        assertThat(lus.getFirst().parametreValidation()).contains("[A-Z]{4}[0-9]{8}");
    }

    @Test
    default void doitLireUnTypeParCodeEtParIdentifiantDansSonTenantSeulement() {
        // Arrange
        LocataireId locataire = TypesIdentifiantFabrique.nouveauLocataire();
        TypeIdentifiant nas = TypesIdentifiantFabrique.type(locataire, TypesIdentifiantFabrique.nas());
        nas.activer(Optional.of(new Justification("Déclaration au ministère")));
        repository().ajouter(nas);

        // Act
        Optional<TypeIdentifiantVue> parCode = lecture().parCode(locataire, "NAS");

        // Assert
        assertThat(parCode).get().extracting(TypeIdentifiantVue::justificationActivation)
                .isEqualTo(Optional.of("Déclaration au ministère"));
        assertThat(lecture().parIdentifiant(locataire, nas.id())).get().extracting(TypeIdentifiantVue::sensibilite).isEqualTo("ELEVEE");
        assertThat(lecture().parCode(TypesIdentifiantFabrique.nouveauLocataire(), "NAS")).isEmpty();
        assertThat(lecture().parIdentifiant(TypesIdentifiantFabrique.nouveauLocataire(), nas.id())).isEmpty();
    }

    private LocataireId typesNasInactifEtNamActif() {
        LocataireId locataire = TypesIdentifiantFabrique.nouveauLocataire();
        repository().ajouter(TypesIdentifiantFabrique.type(locataire, TypesIdentifiantFabrique.nas()));
        TypeIdentifiant nam = TypesIdentifiantFabrique.type(locataire, TypesIdentifiantFabrique.nam());
        nam.activer(Optional.empty());
        repository().ajouter(nam);
        repository().ajouter(TypesIdentifiantFabrique.type(TypesIdentifiantFabrique.nouveauLocataire(), TypesIdentifiantFabrique.nam()));
        return locataire;
    }
}
