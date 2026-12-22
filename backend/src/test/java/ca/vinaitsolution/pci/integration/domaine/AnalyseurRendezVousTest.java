package ca.vinaitsolution.pci.integration.domaine;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.integration.domaine.exception.PatientNonRapproche;
import ca.vinaitsolution.pci.integration.domaine.service.AnalyseurHl7;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageHl7;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageRendezVous;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageSansEffet;
import ca.vinaitsolution.pci.integration.domaine.valeur.PatientTransmis;
import ca.vinaitsolution.pci.integration.doublure.RendezVousFabrique;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.stream.Stream;

import static ca.vinaitsolution.pci.integration.doublure.RendezVousFabrique.DEBUT;
import static ca.vinaitsolution.pci.integration.doublure.RendezVousFabrique.ail;
import static ca.vinaitsolution.pci.integration.doublure.RendezVousFabrique.message;
import static ca.vinaitsolution.pci.integration.doublure.RendezVousFabrique.sch;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Analyse d'un message de rendez-vous {@code SIU} (ST-51, CA-6, CA-7, R-7) : SCH-2 puis SCH-1, SCH-11.4 puis AIS-4, AIL-3 ;
 * {@code S26} sans effet ; un champ requis absent ou démesuré rend le message illisible.
 */
class AnalyseurRendezVousTest {

    private static final LocalDateTime LE_10_A_9_H = LocalDateTime.parse("2026-11-10T09:00");

    @Test
    void doitLireLeRendezVousSonPatientEtSonLieu() {
        // Arrange
        String brut = message("S12", "MSG-R1", sch("PLA-1^ERDV", "RDV-77^ERDV", DEBUT), ail(" CLIN-ORTHO ", "HULL"));

        // Act
        MessageRendezVous lu = (MessageRendezVous) AnalyseurHl7.analyser(brut);

        // Assert
        assertThat(lu.evenement()).isEqualTo("S12");
        assertThat(lu.controle()).isEqualTo("MSG-R1");
        assertThat(lu.patient().identifiants()).containsExactly(new PatientTransmis.Identifiant("H-123", "MR"));
        assertThat(lu.rendezVous()).isEqualTo(new MessageRendezVous.RendezVousTransmis("RDV-77", LE_10_A_9_H, Optional.of("CLIN-ORTHO"),
                Optional.of("HULL")));
    }

    @Test
    void doitPrendreLIdentifiantDuDemandeurEtLeDebutDeLaRessourceADefaut() {
        // Arrange
        String brut = message("S14", "MSG-R2", sch("PLA-1^ERDV", "", ""), "AIS|1||CONSULT^Consultation|202611111430", "AIL|1||");

        // Act
        MessageRendezVous lu = (MessageRendezVous) AnalyseurHl7.analyser(brut);

        // Assert
        assertThat(lu.rendezVous()).isEqualTo(new MessageRendezVous.RendezVousTransmis("PLA-1", LocalDateTime.parse("2026-11-11T14:30"),
                Optional.empty(), Optional.empty()));
    }

    @Test
    void doitPrendreLeDebutDeLaRessourceQuandLaPlanificationSArreteATroisComposantes() {
        // Arrange
        String brut = message("S12", "MSG-R4", "SCH||RDV-77^ERDV|||||Suivi^Suivi||||120^min^1", "AIS|1||CONSULT|202611111430");

        // Act
        MessageRendezVous lu = (MessageRendezVous) AnalyseurHl7.analyser(brut);

        // Assert
        assertThat(lu.rendezVous().debut()).isEqualTo(LocalDateTime.parse("2026-11-11T14:30"));
    }

    @Test
    void doitPrendreLeDebutDeLaRessourceQuandLaPlanificationNaPasDeQuatriemeComposante() {
        // Arrange
        String brut = message("S12", "MSG-R3", "SCH||RDV-77^ERDV|||||Suivi^Suivi||||120^min", "AIS|1||CONSULT|202611111430");

        // Act
        MessageRendezVous lu = (MessageRendezVous) AnalyseurHl7.analyser(brut);

        // Assert
        assertThat(lu.rendezVous().debut()).isEqualTo(LocalDateTime.parse("2026-11-11T14:30"));
    }

    @Test
    void doitLireUnRendezVousSansLieu() {
        // Arrange
        String brut = message("S15", "MSG-R3", sch("", "RDV-77", DEBUT));

        // Act
        MessageRendezVous lu = (MessageRendezVous) AnalyseurHl7.analyser(brut);

        // Assert
        assertThat(lu.rendezVous().clinique()).isEmpty();
        assertThat(lu.rendezVous().etablissement()).isEmpty();
    }

    @Test
    void doitLaisserLAbsenceSansEffetSansLireLeReste() {
        // Arrange
        String brut = "MSH|^~\\&|ERDV|HULL|PCI|SQO|20261102083000||SIU^S26|MSG-R4|P|2.5";

        // Act
        MessageHl7 lu = AnalyseurHl7.analyser(brut);

        // Assert
        assertThat(lu).isEqualTo(new MessageSansEffet("S26", "MSG-R4"));
    }

    static Stream<Arguments> incomplets() {
        String msh = "MSH|^~\\&|ERDV|HULL|PCI|SQO|20261102083000||SIU^S12|M|P|2.5";
        return Stream.of(
                Arguments.of("sans identifiant", message("S12", "M", sch("", " ", DEBUT))),
                Arguments.of("sans début", message("S12", "M", sch("", "RDV-77", ""), "AIS|1||CONSULT|")),
                Arguments.of("sans début ni ressource", message("S12", "M", sch("", "RDV-77", ""))),
                Arguments.of("début illisible", message("S12", "M", sch("", "RDV-77", "2026-11-10"))),
                Arguments.of("identifiant trop long", message("S12", "M", sch("", "R".repeat(51), DEBUT))),
                Arguments.of("clinique trop longue", message("S12", "M", sch("", "RDV-77", DEBUT), ail("C".repeat(21), "HULL"))),
                Arguments.of("sans SCH", String.join("\r", msh, RendezVousFabrique.PID)),
                Arguments.of("sans PID", String.join("\r", msh, sch("", "RDV-77", DEBUT))));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("incomplets")
    void doitRefuserUnRendezVousIncomplet(String cas, String brut) {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> AnalyseurHl7.analyser(brut))
                .satisfies(refus -> assertThat(refus.erreurs().getFirst().code()).isEqualTo(AnalyseurHl7.ILLISIBLE));
    }

    @Test
    void doitAccepterLesBornesDeLIdentifiantEtDeLaClinique() {
        // Arrange
        String brut = message("S12", "M", sch("", "R".repeat(50), DEBUT), ail("C".repeat(20), ""));

        // Act
        MessageRendezVous lu = (MessageRendezVous) AnalyseurHl7.analyser(brut);

        // Assert
        assertThat(lu.rendezVous().identifiant()).hasSize(50);
        assertThat(lu.rendezVous().clinique()).contains("C".repeat(20));
    }

    @Test
    void doitTaireLesValeursDIdentifiantDuPatient() {
        // Arrange
        MessageRendezVous lu = (MessageRendezVous) AnalyseurHl7.analyser(message("S12", "M", sch("", "RDV-77", DEBUT)));

        // Act
        String texte = lu.toString();

        // Assert
        assertThat(texte).doesNotContain("H-123").doesNotContain("Tremblay");
    }

    @Test
    void doitRefuserLeRapprochementAvecUnCodeStable() {
        // Act
        PatientNonRapproche refus = new PatientNonRapproche();

        // Assert
        assertThat(refus.code()).isEqualTo("integration.patient-inconnu");
    }
}
