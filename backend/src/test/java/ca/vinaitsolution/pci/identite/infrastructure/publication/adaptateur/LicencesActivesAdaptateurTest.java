package ca.vinaitsolution.pci.identite.infrastructure.publication.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.identite.doublure.IdentiteFabrique;
import ca.vinaitsolution.pci.identite.doublure.IdentiteMemoire;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** MT-10 b : les licences nommées d'un tenant sont ses seuls utilisateurs actifs. */
class LicencesActivesAdaptateurTest {

    @Test
    void doitDecompterLesUtilisateursActifsDuTenant() {
        // Arrange
        IdentiteMemoire memoire = new IdentiteMemoire();
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        memoire.ajouter(IdentiteFabrique.utilisateur(locataire, "jtremblay"));
        memoire.ajouter(IdentiteFabrique.utilisateur(locataire, "mgagnon"));
        memoire.ajouter(IdentiteFabrique.utilisateur(new LocataireId(UUID.randomUUID()), "lroy"));

        // Act
        long actives = new LicencesActivesAdaptateur(memoire).actives(locataire);

        // Assert
        assertThat(actives).isEqualTo(2);
    }
}
