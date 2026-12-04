package ca.vinaitsolution.pci.patient.infrastructure;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.pagination.Tri;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.commande.ChiffrerNomsEnClairCommande;
import ca.vinaitsolution.pci.patient.application.commande.gestionnaire.ChiffrerNomsEnClairGestionnaire;
import ca.vinaitsolution.pci.patient.application.critere.ChampTriPatient;
import ca.vinaitsolution.pci.patient.application.critere.CriteresLecturePatients;
import ca.vinaitsolution.pci.patient.application.critere.CriteresRecherchePatients;
import ca.vinaitsolution.pci.patient.application.port.ChiffrementNoms;
import ca.vinaitsolution.pci.patient.application.port.NomsEnClair;
import ca.vinaitsolution.pci.patient.application.port.PatientLecture;
import ca.vinaitsolution.pci.patient.application.vue.PatientResumeVue;
import ca.vinaitsolution.pci.patient.application.vue.PatientVue;
import ca.vinaitsolution.pci.patient.domaine.valeur.NomPatient;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

/** Noms écrits en clair avant l'ADR 0040, sur PostgreSQL réel : lus tels quels, puis chiffrés et effacés par la migration. */
class NomsEnClairAdaptateurTest extends IntegrationPostgres {

    private static final CriteresRecherchePatients.Page PAGE = new CriteresRecherchePatients.Page(new Pagination(1, 20),
            new Tri<>(ChampTriPatient.CREATION, true));

    @Autowired
    private NomsEnClair enClair;

    @Autowired
    private ChiffrementNoms noms;

    @Autowired
    private PatientLecture lecture;

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final UUID patient = UUID.randomUUID();

    private void inscrireEnClair() {
        proprietaire().sql("INSERT INTO patient.patient (locataire_id, id, nom, prenom, nom_normalise, date_naissance, etat_identite) "
                + "VALUES (?, ?, 'Côté', 'Ève', 'COTE', DATE '1940-01-01', 'PROVISOIRE')").params(locataire.valeur(), patient).update();
    }

    @Test
    void doitLireTelQuelUnNomEcritAvantLeChiffrement() {
        // Arrange
        inscrireEnClair();

        // Act
        Optional<PatientVue> fiche = lecture.consulter(locataire, new PatientId(patient));

        // Assert
        assertThat(fiche).get().extracting(PatientVue::nom, PatientVue::prenom).containsExactly("Côté", "Ève");
    }

    @Test
    void doitRemettreLesNomsEnClairDuTenantSeulement() {
        // Arrange
        inscrireEnClair();

        // Act
        var lot = enClair.lot(locataire, 10);

        // Assert
        assertThat(lot).singleElement().satisfies(nom -> assertThat(nom.nom()).isEqualTo(new NomPatient("Côté", "Ève")));
        assertThat(enClair.lot(new LocataireId(UUID.randomUUID()), 10)).isEmpty();
    }

    @Test
    void doitChiffrerLeNomEtEffacerSaFormeEnClair() {
        // Arrange
        inscrireEnClair();

        // Act
        int traites = new ChiffrerNomsEnClairGestionnaire(enClair, noms).traiter(new ChiffrerNomsEnClairCommande(locataire, 10));

        // Assert
        assertThat(traites).isEqualTo(1);
        Map<String, Object> ligne = proprietaire().sql("SELECT nom, prenom, nom_normalise, nom_chiffre IS NOT NULL AS chiffre "
                + "FROM patient.patient WHERE id = ?").param(patient).query().singleRow();
        assertThat(ligne).containsEntry("nom", null).containsEntry("prenom", null).containsEntry("nom_normalise", null)
                .containsEntry("chiffre", true);
        assertThat(enClair.lot(locataire, 10)).isEmpty();
    }

    @Test
    void doitRetrouverParLeNomCompletUnPatientMigre() {
        // Arrange
        inscrireEnClair();
        new ChiffrerNomsEnClairGestionnaire(enClair, noms).traiter(new ChiffrerNomsEnClairCommande(locataire, 10));

        // Act
        var page = lecture.rechercher(locataire, new CriteresLecturePatients(Optional.of(noms.empreinteNom(locataire, "cote")),
                Optional.empty(), Optional.empty(), PAGE));

        // Assert
        assertThat(page.elements()).extracting(PatientResumeVue::nom, PatientResumeVue::prenom)
                .containsExactly(tuple("Côté", "Ève"));
    }

    @Test
    void doitIgnorerUnPatientDisparu() {
        // Arrange
        PatientId disparu = new PatientId(UUID.randomUUID());

        // Act
        enClair.proteger(locataire, disparu, noms.proteger(locataire, disparu, new NomPatient("Roy", "Paul")));

        // Assert
        assertThat(lecture.consulter(locataire, disparu)).isEmpty();
    }
}
