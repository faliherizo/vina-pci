package ca.vinaitsolution.pci.organisation.application;

import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.commande.AttribuerClienteleCommande;
import ca.vinaitsolution.pci.organisation.application.commande.gestionnaire.AttribuerClienteleGestionnaire;
import ca.vinaitsolution.pci.organisation.application.vue.ClienteleVue;
import ca.vinaitsolution.pci.organisation.domaine.entite.Installation;
import ca.vinaitsolution.pci.organisation.domaine.entite.Unite;
import ca.vinaitsolution.pci.organisation.domaine.exception.UniteIntrouvable;
import ca.vinaitsolution.pci.organisation.domaine.valeur.ClienteleId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.UniteId;
import ca.vinaitsolution.pci.organisation.doublure.InstallationRepositoryMemoire;
import ca.vinaitsolution.pci.organisation.doublure.OrganisationFabrique;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Clientèle d'une unité (ST-36 b, C-68) : valeur en vigueur du catalogue désigné, retrait, unité inconnue ou hors portée. */
class ClientelesUnitesTest {

    private static final ClienteleVue PEDIATRIE = new ClienteleVue(UUID.randomUUID(), "PED", Map.of("fr-CA", "Pédiatrie"), true);
    private static final ClienteleVue RETIREE = new ClienteleVue(UUID.randomUUID(), "GER", Map.of("fr-CA", "Gériatrie"), false);
    private static final PorteeUtilisateur TOUT_LE_TENANT = permission -> Optional.empty();

    private final InstallationRepositoryMemoire memoire = new InstallationRepositoryMemoire();
    private final Installation installation = OrganisationFabrique.installation(new LocataireId(UUID.randomUUID()), "HGAT");
    private final Unite unite = installation.ouvrirUnite(new UniteId(UUID.randomUUID()), OrganisationFabrique.description("PED"));
    private final AttribuerClienteleGestionnaire attribution = new AttribuerClienteleGestionnaire(memoire,
            locataire -> List.of(PEDIATRIE, RETIREE), TOUT_LE_TENANT);

    ClientelesUnitesTest() {
        memoire.ajouter(installation);
        memoire.ajouter(unite);
    }

    private AttribuerClienteleCommande commande(Optional<UUID> clientele) {
        return new AttribuerClienteleCommande(installation.locataire(), installation.id(), unite.id(), clientele);
    }

    @Test
    void doitRangerLUniteDansUneClienteleEnVigueur() {
        // Act
        attribution.traiter(commande(Optional.of(PEDIATRIE.id())));

        // Assert
        assertThat(memoire.unites()).singleElement().extracting(Unite::clientele).isEqualTo(Optional.of(new ClienteleId(PEDIATRIE.id())));
    }

    @Test
    void doitRetirerLaClienteleDeLUnite() {
        // Arrange
        attribution.traiter(commande(Optional.of(PEDIATRIE.id())));

        // Act
        attribution.traiter(commande(Optional.empty()));

        // Assert
        assertThat(memoire.unites()).singleElement().extracting(Unite::clientele).isEqualTo(Optional.empty());
    }

    static Stream<UUID> clientelesRefusees() {
        return Stream.of(UUID.randomUUID(), RETIREE.id());
    }

    @ParameterizedTest
    @MethodSource("clientelesRefusees")
    void doitRefuserUneClienteleInconnueOuRetiree(UUID clientele) {
        // Arrange
        AttribuerClienteleCommande commande = commande(Optional.of(clientele));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> attribution.traiter(commande))
                .satisfies(erreur -> assertThat(erreur.erreurs()).containsExactly(
                        new ErreurChamp("clienteleId", "organisation.unite.clientele-inconnue")));
    }

    @Test
    void doitRefuserUneUniteInconnue() {
        // Arrange
        AttribuerClienteleCommande commande = new AttribuerClienteleCommande(installation.locataire(), installation.id(),
                new UniteId(UUID.randomUUID()), Optional.of(PEDIATRIE.id()));

        // Act & Assert
        assertThatExceptionOfType(UniteIntrouvable.class).isThrownBy(() -> attribution.traiter(commande));
    }

    @Test
    void doitRefuserUneUniteDUneInstallationHorsDeLaPortee() {
        // Arrange
        AttribuerClienteleGestionnaire limitee = new AttribuerClienteleGestionnaire(memoire, locataire -> List.of(PEDIATRIE),
                permission -> Optional.of(Set.of()));
        AttribuerClienteleCommande commande = commande(Optional.of(PEDIATRIE.id()));

        // Act & Assert
        assertThatExceptionOfType(UniteIntrouvable.class).isThrownBy(() -> limitee.traiter(commande));
    }
}
