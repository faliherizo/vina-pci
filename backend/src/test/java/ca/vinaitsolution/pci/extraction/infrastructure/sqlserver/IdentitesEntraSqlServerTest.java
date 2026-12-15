package ca.vinaitsolution.pci.extraction.infrastructure.sqlserver;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbcLecture;
import ca.vinaitsolution.pci.extraction.application.port.IdentitesEntraOdbc;
import ca.vinaitsolution.pci.extraction.domaine.exception.IdentiteEntraIntrouvable;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CompteOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.IdentiteEntra;
import ca.vinaitsolution.pci.extraction.domaine.valeur.LibelleCle;
import ca.vinaitsolution.pci.extraction.infrastructure.persistance.adaptateur.IdentitesEntraAdaptateur;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * Rattachement Entra sur SQL Server (ST-77) : l'adaptateur de procédure est celui du moteur, et sur un serveur non relié à Entra ID
 * (le conteneur, comme toute installation hors Azure) le rattachement est refusé par un code stable, sans rien consigner. Le chemin
 * heureux exige Azure SQL : il est éprouvé par la procédure d'essai du guide d'exploitation (CA-7).
 */
class IdentitesEntraSqlServerTest extends IntegrationSqlServer {

    @Autowired
    private IdentitesEntraOdbc identites;

    @Autowired
    private ComptesOdbcLecture lecture;

    @Test
    void doitEmployerLaProcedureDuMoteur() {
        // Act
        IdentitesEntraOdbc implementation = identites;

        // Assert
        assertThat(implementation).isInstanceOf(IdentitesEntraAdaptateur.class);
    }

    @Test
    void doitRefuserUneIdentiteQueLeServeurNeResoutPasSansRienConsigner() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        CompteOdbc compte = new CompteOdbc(new IdentiteEntra("analyste." + UUID.randomUUID().toString().substring(0, 8) + "@exemple.ca").nom(),
                new LibelleCle("Power BI"), new Acteur("pilote-1"));

        // Act
        Throwable erreur = catchThrowable(() -> identites.rattacher(locataire, compte));

        // Assert
        assertThat(erreur).isInstanceOf(IdentiteEntraIntrouvable.class);
        assertThat(lecture.actifs(locataire)).isEmpty();
    }
}
