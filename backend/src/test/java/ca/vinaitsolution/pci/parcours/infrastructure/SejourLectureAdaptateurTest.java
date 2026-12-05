package ca.vinaitsolution.pci.parcours.infrastructure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.port.SejourLecture;
import ca.vinaitsolution.pci.parcours.application.vue.SejourVue;
import ca.vinaitsolution.pci.parcours.domaine.entite.Sejour;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.parcours.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.parcours.doublure.ParcoursFabrique;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** ST-38 b, R-3 : lecture des séjours de plusieurs dossiers réunis contre PostgreSQL réel (requête dérivée {@code PatientIdIn}). */
class SejourLectureAdaptateurTest extends IntegrationPostgres {

    private static final InstallationRef HULL = new InstallationRef(UUID.randomUUID());

    @Autowired
    private SejourRepository sejours;

    @Autowired
    private SejourLecture lecture;

    @Test
    void doitListerLesSejoursDeTousLesDossiersDonnesDansLeurTenantSeulement() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Sejour survivant = sejour(locataire, "V-1");
        Sejour absorbe = sejour(locataire, "V-2");
        sejour(locataire, "V-3");
        List<PatientRef> dossiers = List.of(survivant.contexte().patient(), absorbe.contexte().patient());

        // Act
        List<SejourVue> vues = lecture.sejoursDe(locataire, dossiers);

        // Assert
        assertThat(vues).extracting(SejourVue::patientId).containsExactlyInAnyOrder(
                survivant.contexte().patient().valeur(), absorbe.contexte().patient().valeur());
        assertThat(lecture.sejoursDe(new LocataireId(UUID.randomUUID()), dossiers)).isEmpty();
    }

    private Sejour sejour(LocataireId locataire, String numero) {
        Sejour sejour = ParcoursFabrique.sejour(locataire, HULL, numero);
        sejours.ajouter(sejour);
        return sejour;
    }
}
