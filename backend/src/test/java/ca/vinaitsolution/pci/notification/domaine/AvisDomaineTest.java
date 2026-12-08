package ca.vinaitsolution.pci.notification.domaine;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.notification.domaine.entite.Avis;
import ca.vinaitsolution.pci.notification.domaine.entite.ParametresNotification;
import ca.vinaitsolution.pci.notification.domaine.exception.AvisIntrouvable;
import ca.vinaitsolution.pci.notification.domaine.valeur.AvisId;
import ca.vinaitsolution.pci.notification.domaine.valeur.TypeNotification;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/** Avis dans l'application et paramètres du tenant (ST-32) : visibilité par permission, canal courriel actif par défaut. */
class AvisDomaineTest {

    private static final LocataireId LOCATAIRE = new LocataireId(UUID.randomUUID());
    private static final AvisId ID = new AvisId(UUID.randomUUID());
    private static final Instant MOMENT = Instant.parse("2026-12-04T10:00:00Z");

    @ParameterizedTest
    @CsvSource({"ALERTE_PORTEUR, alerte.lire", "MESSAGE_EN_EXCEPTION, integration.lire",
        "EVENEMENT_SECURITE, securite.evenements.gerer", "COMPLICATION, evenement.lire",
        "PORTEUR_ATTENDU, parcours.lire"})
    void doitRendreVisibleChaqueTypeParLaPermissionDeSaVue(TypeNotification type, String permission) {
        // Act
        Set<TypeNotification> visibles = TypeNotification.visibles(Set.of(permission, "patient.lire"));

        // Assert
        assertThat(visibles).containsExactly(type);
    }

    @Test
    void doitNeRienRendreVisibleSansPermissionDeVue() {
        // Act
        Set<TypeNotification> visibles = TypeNotification.visibles(Set.of("patient.lire"));

        // Assert
        assertThat(visibles).isEmpty();
    }

    @Test
    void doitMontrerUnAvisAuLecteurQuiDetientLaPermission() {
        // Arrange
        Avis avis = new Avis(LOCATAIRE, ID, TypeNotification.COMPLICATION, MOMENT);

        // Act
        boolean visible = avis.estVisibleAvec(Set.of("evenement.lire"));

        // Assert
        assertThat(visible).isTrue();
    }

    @Test
    void doitTaireUnAvisAuLecteurSansLaPermission() {
        // Arrange
        Avis avis = new Avis(LOCATAIRE, ID, TypeNotification.COMPLICATION, MOMENT);

        // Act
        boolean visible = avis.estVisibleAvec(Set.of("alerte.lire"));

        // Assert
        assertThat(visible).isFalse();
    }

    static Stream<Arguments> constructionsIncompletes() {
        return Stream.of(
                Arguments.of("tenant", (ThrowingCallable) () -> new Avis(null, ID, TypeNotification.COMPLICATION, MOMENT)),
                Arguments.of("identifiant", (ThrowingCallable) () -> new Avis(LOCATAIRE, null, TypeNotification.COMPLICATION, MOMENT)),
                Arguments.of("type", (ThrowingCallable) () -> new Avis(LOCATAIRE, ID, null, MOMENT)),
                Arguments.of("moment", (ThrowingCallable) () -> new Avis(LOCATAIRE, ID, TypeNotification.COMPLICATION, null)),
                Arguments.of("valeur de l'identifiant", (ThrowingCallable) () -> new AvisId(null)),
                Arguments.of("tenant des paramètres", (ThrowingCallable) () -> new ParametresNotification(null, true)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("constructionsIncompletes")
    void doitExigerChaqueComposante(String composante, ThrowingCallable construction) {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(construction);
    }

    @Test
    void doitGarderLeCourrielActifPourUnTenantSansParametres() {
        // Act
        ParametresNotification parametres = ParametresNotification.parDefaut(LOCATAIRE);

        // Assert
        assertThat(parametres.estCourrielActif()).isTrue();
    }

    @Test
    void doitTaireUnAvisIntrouvableSousUnCodeStable() {
        // Act
        AvisIntrouvable introuvable = new AvisIntrouvable();

        // Assert
        assertThat(introuvable.code()).isEqualTo("notification.avis.introuvable");
    }
}
