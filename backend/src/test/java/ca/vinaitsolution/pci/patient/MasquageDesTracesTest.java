package ca.vinaitsolution.pci.patient;

import ca.vinaitsolution.pci.patient.api.dto.IdentifiantSaisiDemande;
import ca.vinaitsolution.pci.patient.api.dto.NouveauPatientDemande;
import ca.vinaitsolution.pci.patient.api.dto.PatientReponse;
import ca.vinaitsolution.pci.patient.api.dto.PatientResumeReponse;
import ca.vinaitsolution.pci.patient.api.dto.RecherchePatientsDemande;
import ca.vinaitsolution.pci.patient.api.dto.ValeurDemasqueeReponse;
import ca.vinaitsolution.pci.patient.application.commande.CreerPatientCommande;
import ca.vinaitsolution.pci.patient.application.validator.CreationPatientValidee;
import ca.vinaitsolution.pci.patient.application.vue.DonneesDeclarationVue;
import ca.vinaitsolution.pci.patient.application.vue.IdentiteVue;
import ca.vinaitsolution.pci.patient.application.vue.PatientResumeVue;
import ca.vinaitsolution.pci.patient.application.vue.PatientVue;
import ca.vinaitsolution.pci.patient.application.vue.TypeIdentifiantPatientVue;
import ca.vinaitsolution.pci.patient.application.vue.ValeurDemasqueeVue;
import ca.vinaitsolution.pci.patient.application.vue.VerificationIdentifiantVue;
import ca.vinaitsolution.pci.patient.domaine.valeur.DateNaissance;
import ca.vinaitsolution.pci.patient.domaine.valeur.EtatCivil;
import ca.vinaitsolution.pci.patient.domaine.valeur.NomPatient;
import ca.vinaitsolution.pci.patient.domaine.valeur.TypeIdentifiantRef;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Loi 25 et normes §3.4 : un objet qui porte une valeur d'identifiant ou le nom du patient (ADR 0040) ne les révèle jamais dans une
 * trace ou un journal.
 */
class MasquageDesTracesTest {

    private static final String NAS = "046454286";
    private static final String NOM = "Tremblay";
    private static final String PRENOM = "Jeanne";
    private static final LocalDate NAISSANCE = LocalDate.of(1985, 4, 12);

    static Stream<Arguments> porteurs() {
        TypeIdentifiantPatientVue type = new TypeIdentifiantPatientVue(new TypeIdentifiantRef(UUID.randomUUID()), false,
                3, true, true);
        return Stream.of(Arguments.of(new IdentifiantSaisiDemande("NAS", null, NAS)),
                Arguments.of(new ValeurDemasqueeReponse(NAS)), Arguments.of(new ValeurDemasqueeVue(NAS)),
                Arguments.of(new CreationPatientValidee.Identifiant(type, Optional.empty(), NAS)),
                Arguments.of(new CreerPatientCommande.Identifiant("NAS", Optional.empty(), NAS)),
                Arguments.of(new RecherchePatientsDemande.IdentifiantRecherche("NAS", NAS)),
                Arguments.of(new VerificationIdentifiantVue(type, true, NAS)),
                Arguments.of(new DonneesDeclarationVue(Optional.of(NAS), NAISSANCE, Optional.of("F"))));
    }

    static Stream<Arguments> porteursDuNom() {
        UUID id = UUID.randomUUID();
        NomPatient nom = new NomPatient(NOM, PRENOM);
        return Stream.of(Arguments.of(nom), Arguments.of(new EtatCivil(nom, new DateNaissance(NAISSANCE))),
                Arguments.of(new PatientVue(id, NOM, PRENOM, NAISSANCE, "PROVISOIRE", List.of(), Optional.empty())),
                Arguments.of(new IdentiteVue(id, NOM, PRENOM, NAISSANCE)),
                Arguments.of(new PatientResumeVue(id, NOM, PRENOM, NAISSANCE, "PROVISOIRE")),
                Arguments.of(new NouveauPatientDemande(NOM, PRENOM, NAISSANCE, List.of(), null)),
                Arguments.of(new PatientResumeReponse(id, NOM, PRENOM, NAISSANCE, "PROVISOIRE")),
                Arguments.of(new PatientReponse(id, NOM, PRENOM, NAISSANCE, "PROVISOIRE", List.of(), null)),
                Arguments.of(new RecherchePatientsDemande(NOM + " " + PRENOM, NAISSANCE, null, 0, 20, null)));
    }

    @ParameterizedTest
    @MethodSource("porteursDuNom")
    void doitMasquerLeNomDansLaTrace(Object porteur) {
        // Act
        String trace = porteur.toString();

        // Assert
        assertThat(trace).doesNotContain(NOM, PRENOM).contains("***");
    }

    @ParameterizedTest
    @MethodSource("porteurs")
    void doitMasquerLaValeurDansLaTrace(Object porteur) {
        // Act
        String trace = porteur.toString();

        // Assert
        assertThat(trace).doesNotContain(NAS).startsWith(porteur.getClass().getSimpleName() + "[");
    }
}
