package ca.vinaitsolution.pci.locataire.infrastructure.sqlserver;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.domaine.entite.Locataire;
import ca.vinaitsolution.pci.locataire.domaine.port.LocataireRepository;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CodeLocataire;
import ca.vinaitsolution.pci.locataire.domaine.valeur.FuseauHoraire;
import ca.vinaitsolution.pci.locataire.domaine.valeur.LanguesActives;
import ca.vinaitsolution.pci.locataire.domaine.valeur.NomLocataire;
import ca.vinaitsolution.pci.locataire.domaine.valeur.ProfilLocataire;
import ca.vinaitsolution.pci.locataire.domaine.valeur.SujetAdministrateur;
import ca.vinaitsolution.pci.locataire.doublure.LocataireFabrique;
import ca.vinaitsolution.pci.locataire.doublure.LocataireRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat du registre des tenants exécuté contre l'adaptateur JPA sur SQL Server (ST-70 c). */
class LocataireRepositorySqlServerTest extends IntegrationSqlServer implements LocataireRepositoryContrat {

    @Autowired
    private LocataireRepository locataires;

    @Override
    public LocataireRepository locataires() {
        return locataires;
    }

    @Test
    void doitConserverLesAccentsAvecDesParametresEnVarchar() {
        // Arrange
        Locataire accentue = Locataire.inscrire(new LocataireId(UUID.randomUUID()), new ProfilLocataire(
                new CodeLocataire(LocataireFabrique.codeUnique()), new NomLocataire("Hôpital Sainte-Thérèse-de-l'Enfant-Jésus"),
                new LanguesActives(List.of("fr-CA")), new FuseauHoraire("America/Toronto")), new SujetAdministrateur("gestionnaire@hopital"));
        locataires.ajouter(accentue);

        // Act
        Optional<Locataire> relu = locataires.charger(accentue.id());

        // Assert
        assertThat(relu).get().satisfies(locataire -> {
            assertThat(locataire.profil().nom().valeur()).isEqualTo("Hôpital Sainte-Thérèse-de-l'Enfant-Jésus");
            assertThat(locataire.administrateurInitial().valeur()).isEqualTo("gestionnaire@hopital");
        });
    }
}
