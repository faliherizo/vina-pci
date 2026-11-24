package ca.vinaitsolution.pci.evenement.api;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.evenement.api.dto.RapportEvenementsReponse;
import ca.vinaitsolution.pci.evenement.api.mappeur.RapportEvenementsMappeur;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RapportEvenementsMappeurTest {

    @Test
    void uneInstallationHorsPorteeDonneUnRapportVide() {
        // Arrange
        Pagination pagination = new Pagination(2, 10);

        // Act
        RapportEvenementsReponse reponse = RapportEvenementsMappeur.vide(pagination);

        // Assert
        assertThat(reponse).isEqualTo(new RapportEvenementsReponse(0, List.of(), List.of(), 2, 10, 0));
    }
}
