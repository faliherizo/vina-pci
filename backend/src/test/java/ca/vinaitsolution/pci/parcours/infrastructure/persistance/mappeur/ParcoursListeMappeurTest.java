package ca.vinaitsolution.pci.parcours.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.vue.CliniqueVue;
import ca.vinaitsolution.pci.parcours.application.vue.SejourListeVue;
import ca.vinaitsolution.pci.parcours.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.parcours.doublure.ParcoursFabrique;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.enregistrement.SejourListeEnregistrement;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.jpa.ContexteCliniqueJpa;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.jpa.SejourJpa;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Contexte clinique d'un séjour listé : médecin, spécialité et raison d'admission rendus tels que lus, valeurs absentes à vide. */
class ParcoursListeMappeurTest {

    private static SejourListeEnregistrement ligne(ContexteCliniqueJpa clinique) {
        return new SejourListeEnregistrement(new SejourJpa(ParcoursFabrique.sejour(new LocataireId(UUID.randomUUID()),
                new InstallationRef(UUID.randomUUID()), "V-1001"), clinique), 3);
    }

    @Test
    void doitRendreLeMedecinEtLaSpecialiteLus() {
        // Arrange
        SejourListeEnregistrement ligne = ligne(new ContexteCliniqueJpa("CLINIBASE", "M1", "Dupont", "CLINIBASE", "CHIR", null, null, null,
                null, null, null, null));

        // Act
        SejourListeVue vue = ParcoursListeMappeur.sejour(ligne);

        // Assert
        assertThat(vue.clinique().medecinTraitant()).contains(new CliniqueVue.MedecinVue("M1", "Dupont"));
        assertThat(vue.clinique().specialite()).contains(new CliniqueVue.CodeVue("CLINIBASE", "CHIR", Map.of()));
        assertThat(vue.clinique().raisonAdmission()).isEmpty();
    }

    @Test
    void doitRendreANomEtSystemeVidesUnMedecinEtUneRaisonSansEux() {
        // Arrange
        SejourListeEnregistrement ligne = ligne(new ContexteCliniqueJpa(null, "M1", null, null, null, null, "URG", null, null, null, null,
                null));

        // Act
        SejourListeVue vue = ParcoursListeMappeur.sejour(ligne);

        // Assert
        assertThat(vue.clinique().medecinTraitant()).isEqualTo(Optional.of(new CliniqueVue.MedecinVue("M1", "")));
        assertThat(vue.clinique().raisonAdmission()).contains(new CliniqueVue.CodeVue("", "URG", Map.of()));
    }
}
