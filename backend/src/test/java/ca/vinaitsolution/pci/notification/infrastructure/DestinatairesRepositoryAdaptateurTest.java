package ca.vinaitsolution.pci.notification.infrastructure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.notification.domaine.entite.Destinataires;
import ca.vinaitsolution.pci.notification.domaine.port.DestinatairesRepository;
import ca.vinaitsolution.pci.notification.doublure.DestinatairesRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat des destinataires contre Spring Data JPA et PostgreSQL ; un type retiré du code est ignoré à la lecture. */
class DestinatairesRepositoryAdaptateurTest extends IntegrationPostgres implements DestinatairesRepositoryContrat {

    @Autowired
    private DestinatairesRepository destinataires;

    @Override
    public DestinatairesRepository destinataires() {
        return destinataires;
    }

    @Test
    void doitIgnorerUnTypeRetireDuCode() {
        // Arrange
        UUID locataire = UUID.randomUUID();
        proprietaire().sql("INSERT INTO notification.destinataires (locataire_id, par_type) VALUES (:l, "
                + "'{\"RETIRE\": [\"a@exemple.ca\"], \"ALERTE_PORTEUR\": [\"b@exemple.ca\"]}')").param("l", locataire).update();

        // Act
        Destinataires lus = destinataires.charger(new LocataireId(locataire));

        // Assert
        assertThat(lus.parType()).extractingFromEntries(entree -> entree.getKey().name()).containsExactly("ALERTE_PORTEUR");
    }
}
