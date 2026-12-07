package ca.vinaitsolution.pci.parcours.doublure;

import ca.vinaitsolution.pci.commun.domaine.exception.ExceptionMetier;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.port.EnregistrementRendezVous;
import ca.vinaitsolution.pci.parcours.application.vue.RendezVousRecuVue;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Contrat du port publié {@link EnregistrementRendezVous} (ST-51, R-3) : vrai si le rendez-vous change (création, déplacement,
 * annulation), faux s'il est identique ou si l'annulation vise un rendez-vous inconnu ou déjà annulé ; refus d'un autre patient ;
 * chaque tenant a ses rendez-vous. Exécuté contre la doublure du module integration et contre l'adaptateur réel (LSP).
 */
public interface EnregistrementRendezVousContrat {

    LocalDateTime DEBUT = LocalDateTime.parse("2099-11-10T09:00");

    EnregistrementRendezVous enregistrement();

    LocataireId locataire();

    LocataireId voisin();

    private static RendezVousRecuVue recu(UUID patient, String identifiant, LocalDateTime debut, boolean estAnnule) {
        return new RendezVousRecuVue(patient, RendezVousFabrique.HULL.valeur(), new RendezVousRecuVue.Source("ERDV", identifiant), debut,
                Optional.of("CLIN-ORTHO"), estAnnule, false);
    }

    private static String identifiant() {
        return "RDV-" + UUID.randomUUID().toString().substring(0, 8);
    }

    @Test
    default void doitCreerUnRendezVousInconnuPuisIgnorerLeMemeMessage() {
        // Arrange
        UUID patient = UUID.randomUUID();
        String identifiant = identifiant();
        boolean estCree = enregistrement().recevoir(locataire(), recu(patient, identifiant, DEBUT, false));

        // Act
        boolean deNouveau = enregistrement().recevoir(locataire(), recu(patient, identifiant, DEBUT, false));

        // Assert
        assertThat(estCree).isTrue();
        assertThat(deNouveau).isFalse();
    }

    @Test
    default void doitDeplacerPuisAnnulerUneSeuleFois() {
        // Arrange
        UUID patient = UUID.randomUUID();
        String identifiant = identifiant();
        enregistrement().recevoir(locataire(), recu(patient, identifiant, DEBUT, false));
        boolean estDeplace = enregistrement().recevoir(locataire(), recu(patient, identifiant, DEBUT.plusDays(1), false));
        boolean estAnnule = enregistrement().recevoir(locataire(), recu(patient, identifiant, DEBUT.plusDays(1), true));

        // Act
        boolean deNouveau = enregistrement().recevoir(locataire(), recu(patient, identifiant, DEBUT.plusDays(1), true));

        // Assert
        assertThat(estDeplace).isTrue();
        assertThat(estAnnule).isTrue();
        assertThat(deNouveau).isFalse();
    }

    @Test
    default void doitLaisserSansEffetLAnnulationDUnRendezVousInconnu() {
        // Act
        boolean estModifie = enregistrement().recevoir(locataire(), recu(UUID.randomUUID(), identifiant(), DEBUT, true));

        // Assert
        assertThat(estModifie).isFalse();
    }

    @Test
    default void doitRefuserLeRendezVousConnuPourUnAutrePatient() {
        // Arrange
        String identifiant = identifiant();
        enregistrement().recevoir(locataire(), recu(UUID.randomUUID(), identifiant, DEBUT, false));
        RendezVousRecuVue autre = recu(UUID.randomUUID(), identifiant, DEBUT, false);

        // Act & Assert
        assertThatExceptionOfType(ExceptionMetier.class).isThrownBy(() -> enregistrement().recevoir(locataire(), autre))
                .satisfies(refus -> assertThat(refus.code()).isEqualTo("parcours.rendez-vous.autre-patient"));
    }

    @Test
    default void doitGarderLesRendezVousDeChaqueTenant() {
        // Arrange
        UUID patient = UUID.randomUUID();
        String identifiant = identifiant();
        enregistrement().recevoir(voisin(), recu(patient, identifiant, DEBUT, false));

        // Act
        boolean estCree = enregistrement().recevoir(locataire(), recu(patient, identifiant, DEBUT, false));

        // Assert
        assertThat(estCree).isTrue();
    }
}
