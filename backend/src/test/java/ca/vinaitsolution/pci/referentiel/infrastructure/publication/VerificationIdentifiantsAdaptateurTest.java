package ca.vinaitsolution.pci.referentiel.infrastructure.publication;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.referentiel.application.port.TypeIdentifiantLecture;
import ca.vinaitsolution.pci.referentiel.application.requete.VerifierIdentifiantRequete;
import ca.vinaitsolution.pci.referentiel.application.requete.gestionnaire.VerifierIdentifiantGestionnaire;
import ca.vinaitsolution.pci.referentiel.application.vue.IdentifiantVerifieVue;
import ca.vinaitsolution.pci.referentiel.application.vue.TypeIdentifiantVue;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.TypeIdentifiantId;
import ca.vinaitsolution.pci.referentiel.infrastructure.publication.adaptateur.VerificationIdentifiantsAdaptateur;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Port publié du référentiel : la vérification d'une saisie et le type d'identifiant sont rendus tels que le module les établit. */
class VerificationIdentifiantsAdaptateurTest {

    private static final LocataireId TENANT = new LocataireId(UUID.fromString("00000000-0000-4000-8000-000000000001"));
    private static final UUID TYPE = UUID.fromString("00000000-0000-4000-8000-0000000000b1");

    private final VerifierIdentifiantGestionnaire verification = mock(VerifierIdentifiantGestionnaire.class);
    private final TypeIdentifiantLecture types = mock(TypeIdentifiantLecture.class);
    private final VerificationIdentifiantsAdaptateur adaptateur = new VerificationIdentifiantsAdaptateur(verification, types);

    @Test
    void doitRendreLaVerificationDeLaSaisie() {
        // Arrange
        IdentifiantVerifieVue verifie = mock(IdentifiantVerifieVue.class);
        when(verification.traiter(new VerifierIdentifiantRequete(TENANT, "NAM", "saisie"))).thenReturn(Optional.of(verifie));

        // Act
        Optional<IdentifiantVerifieVue> resultat = adaptateur.verifier(TENANT, "NAM", "saisie");

        // Assert
        assertThat(resultat).containsSame(verifie);
    }

    @Test
    void doitRendreLeTypeDIdentifiantDuTenant() {
        // Arrange
        TypeIdentifiantVue type = mock(TypeIdentifiantVue.class);
        when(types.parIdentifiant(TENANT, new TypeIdentifiantId(TYPE))).thenReturn(Optional.of(type));

        // Act
        Optional<TypeIdentifiantVue> resultat = adaptateur.type(TENANT, TYPE.toString());

        // Assert
        assertThat(resultat).containsSame(type);
    }
}
