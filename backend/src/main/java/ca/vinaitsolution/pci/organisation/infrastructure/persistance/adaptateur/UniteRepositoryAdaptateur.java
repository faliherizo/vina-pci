package ca.vinaitsolution.pci.organisation.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.organisation.domaine.entite.Unite;
import ca.vinaitsolution.pci.organisation.domaine.exception.CodeDejaUtilise;
import ca.vinaitsolution.pci.organisation.domaine.port.UniteRepository;
import ca.vinaitsolution.pci.organisation.infrastructure.persistance.sql.OrganisationSql;
import org.springframework.dao.DuplicateKeyException;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.ClienteleId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.InstallationId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.UniteId;
import ca.vinaitsolution.pci.organisation.infrastructure.persistance.mappeur.OrganisationLigneMappeur;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Types;
import java.util.Optional;

/** La clé étrangère composite (tenant, installation) interdit de rattacher une unité à l'installation d'un autre tenant. */
@Repository
public class UniteRepositoryAdaptateur implements UniteRepository {

    private final JdbcClient jdbc;
    private final PorteeLocataire portee;

    public UniteRepositoryAdaptateur(JdbcClient jdbc, PorteeLocataire portee) {
        this.jdbc = jdbc;
        this.portee = portee;
    }

    @Override
    @Transactional
    public void ajouter(Unite unite) {
        portee.appliquer(unite.locataire());
        try {
            jdbc.sql(OrganisationSql.INSERTION_UNITE)
                    .param("locataire", unite.locataire().valeur()).param("id", unite.id().valeur())
                    .param("installation", unite.installation().valeur())
                    .param("code", unite.description().code().valeur())
                    .param("nom", unite.description().nom().valeur())
                    .update();
        } catch (DuplicateKeyException exception) {
            throw new CodeDejaUtilise(CodeDejaUtilise.UNITE);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Unite> charger(LocataireId locataire, InstallationId installation, UniteId unite) {
        portee.appliquer(locataire);
        return jdbc.sql(OrganisationSql.UNITE).param("locataire", locataire.valeur()).param("installation", installation.valeur())
                .param("id", unite.valeur()).query((ligne, rang) -> OrganisationLigneMappeur.uniteEntite(locataire, ligne)).optional();
    }

    @Override
    @Transactional
    public void mettreAJour(Unite unite) {
        portee.appliquer(unite.locataire());
        jdbc.sql(OrganisationSql.CLIENTELE_UNITE).param("locataire", unite.locataire().valeur())
                .param("installation", unite.installation().valeur()).param("id", unite.id().valeur())
                .param("clientele", unite.clientele().map(ClienteleId::valeur).orElse(null), Types.OTHER).update();
    }
}
