package ca.vinaitsolution.pci.alerte.doublure;

import ca.vinaitsolution.pci.alerte.application.port.StatutPorteur;
import ca.vinaitsolution.pci.alerte.application.vue.PortageActifVue;
import ca.vinaitsolution.pci.alerte.domaine.entite.Portage;
import ca.vinaitsolution.pci.alerte.domaine.port.PortageRepository;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat du statut de porteur publié (ST-22), exécuté contre la doublure et contre PostgreSQL (LSP). */
public interface StatutPorteurContrat {

    PortageRepository portages();

    StatutPorteur statut();

    @Test
    default void doitRendreLesPortagesActifsLeJourDuPatientSeulement() {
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
        var rendus = statut().actifsLe(locataire, patient.valeur().toString(), LocalDate.parse("2026-10-20"));

        // Assert
        assertThat(rendus).containsExactly(new PortageActifVue(actif.id().valeur(), AlerteFabrique.EPC.valeur(), AlerteFabrique.DEBUT));
    }

    @Test
    default void doitIgnorerUnPortageNonEncoreDebuteOuDUnAutreTenant() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        PatientRef patient = new PatientRef(UUID.randomUUID());
        portages().ajouter(AlerteFabrique.portage(locataire, patient));

        // Act
        var avantLeDebut = statut().actifsLe(locataire, patient.valeur().toString(), AlerteFabrique.DEBUT.minusDays(1));

        // Assert
        assertThat(avantLeDebut).isEmpty();
        assertThat(statut().actifsLe(new LocataireId(UUID.randomUUID()), patient.valeur().toString(), AlerteFabrique.DEBUT)).isEmpty();
    }
}
