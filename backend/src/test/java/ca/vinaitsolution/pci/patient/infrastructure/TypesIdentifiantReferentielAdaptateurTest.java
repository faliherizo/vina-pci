package ca.vinaitsolution.pci.patient.infrastructure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.vue.TypeIdentifiantPatientVue;
import ca.vinaitsolution.pci.patient.application.vue.VerificationIdentifiantVue;
import ca.vinaitsolution.pci.patient.domaine.valeur.TypeIdentifiantRef;
import ca.vinaitsolution.pci.patient.infrastructure.referentiel.adaptateur.TypesIdentifiantReferentielAdaptateur;
import ca.vinaitsolution.pci.referentiel.application.port.VerificationIdentifiants;
import ca.vinaitsolution.pci.referentiel.application.vue.IdentifiantVerifieVue;
import ca.vinaitsolution.pci.referentiel.application.vue.TypeIdentifiantVue;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Couche anticorruption : traduction fidèle du port publié par le référentiel. */
class TypesIdentifiantReferentielAdaptateurTest {

    private static final LocataireId LOCATAIRE = new LocataireId(UUID.randomUUID());
    private static final TypeIdentifiantVue DOSSIER = new TypeIdentifiantVue(UUID.randomUUID(), "DOSSIER",
            Map.of("fr-CA", "Dossier"), "INSTALLATION", "AUCUNE", Optional.empty(), "MODEREE", 2, true, false, true,
            Optional.empty());
    private final TypesIdentifiantReferentielAdaptateur adaptateur = new TypesIdentifiantReferentielAdaptateur(
            new VerificationIdentifiants() {
                @Override
                public Optional<IdentifiantVerifieVue> verifier(LocataireId locataire, String code, String valeur) {
                    return Optional.of(new IdentifiantVerifieVue(DOSSIER, true, "H123"));
                }

                @Override
                public Optional<TypeIdentifiantVue> type(LocataireId locataire, String id) {
                    return Optional.of(DOSSIER).filter(type -> type.id().toString().equals(id));
                }
            });

    @Test
    void doitTraduireUneVerification() {
        // Act
        Optional<VerificationIdentifiantVue> verification = adaptateur.verifier(LOCATAIRE, "DOSSIER", "H-123");

        // Assert
        assertThat(verification).contains(new VerificationIdentifiantVue(new TypeIdentifiantPatientVue(
                new TypeIdentifiantRef(DOSSIER.id()), true, 2, true, false), true, "H123"));
    }

    @Test
    void doitTrouverUnTypeParSaReference() {
        // Act
        Optional<TypeIdentifiantPatientVue> type = adaptateur.type(LOCATAIRE, new TypeIdentifiantRef(DOSSIER.id()));

        // Assert
        assertThat(type).get().extracting(TypeIdentifiantPatientVue::exigeInstallation).isEqualTo(true);
    }

    @Test
    void doitMasquerLaValeurDansLaTraceDUneVerification() {
        // Act
        String trace = adaptateur.verifier(LOCATAIRE, "DOSSIER", "H-123").orElseThrow().toString();

        // Assert
        assertThat(trace).doesNotContain("H123");
    }
}
