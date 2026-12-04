package ca.vinaitsolution.pci.organisation.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.port.Clienteles;
import ca.vinaitsolution.pci.organisation.application.vue.ClienteleVue;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contrat du port publié {@link Clienteles} (ST-36 b), exécuté contre l'adaptateur de l'organisation et contre la doublure de
 * l'analytique (LSP) : valeurs du catalogue désigné, retirées comprises ; aucune sans désignation ; jamais celles d'un autre tenant.
 */
public interface ClientelesContrat {

    ClienteleVue PEDIATRIE = new ClienteleVue(UUID.fromString("5d1c0000-0000-4000-8000-0000000000d1"), "PED",
            Map.of("fr-CA", "Pédiatrie", "en-CA", "Pediatrics"), true);
    ClienteleVue GERIATRIE = new ClienteleVue(UUID.fromString("5d1c0000-0000-4000-8000-0000000000d2"), "GER",
            Map.of("fr-CA", "Gériatrie"), false);

    Clienteles clienteles();

    /** Le tenant désigne un catalogue portant ces valeurs. */
    void designer(LocataireId locataire, List<ClienteleVue> valeurs);

    @Test
    default void doitRendreLesValeursDuCatalogueDesigneRetireesComprises() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        designer(locataire, List.of(PEDIATRIE, GERIATRIE));

        // Act
        List<ClienteleVue> lues = clienteles().clienteles(locataire);

        // Assert
        assertThat(lues).containsExactlyInAnyOrder(PEDIATRIE, GERIATRIE);
    }

    @Test
    default void doitNeRienRendreSansDesignationNiPourUnAutreTenant() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        designer(locataire, List.of(PEDIATRIE));

        // Act
        List<ClienteleVue> lues = clienteles().clienteles(new LocataireId(UUID.randomUUID()));

        // Assert
        assertThat(lues).isEmpty();
    }
}
