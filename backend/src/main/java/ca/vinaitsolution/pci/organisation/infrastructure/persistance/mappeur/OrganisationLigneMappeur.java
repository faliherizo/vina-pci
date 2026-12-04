package ca.vinaitsolution.pci.organisation.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.organisation.application.vue.UniteVue;
import ca.vinaitsolution.pci.organisation.domaine.entite.Unite;
import ca.vinaitsolution.pci.organisation.domaine.valeur.ClienteleId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.UniteId;
import ca.vinaitsolution.pci.organisation.domaine.entite.Installation;
import ca.vinaitsolution.pci.organisation.domaine.valeur.CodeStructure;
import ca.vinaitsolution.pci.organisation.domaine.valeur.Description;
import ca.vinaitsolution.pci.organisation.domaine.valeur.InstallationId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.NomStructure;
import ca.vinaitsolution.pci.organisation.domaine.valeur.PeriodeActivite;
import ca.vinaitsolution.pci.organisation.domaine.valeur.TypeInstallationId;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/** Lignes SQL → agrégat ou vues. */
public final class OrganisationLigneMappeur {

    private OrganisationLigneMappeur() {
    }

    public static Installation installation(ResultSet ligne) throws SQLException {
        Installation installation = new Installation(new InstallationId(ligne.getObject("id", UUID.class)),
                new LocataireId(ligne.getObject("locataire_id", UUID.class)),
                new Description(new CodeStructure(ligne.getString("code")), new NomStructure(ligne.getString("nom"))),
                new PeriodeActivite(ligne.getObject("active_du", LocalDate.class),
                        Optional.ofNullable(ligne.getObject("active_au", LocalDate.class))));
        Optional.ofNullable(ligne.getObject("type_installation_id", UUID.class)).map(TypeInstallationId::new)
                .ifPresent(installation::classer);
        return installation;
    }

    public static InstallationVue vue(ResultSet ligne) throws SQLException {
        return new InstallationVue(ligne.getObject("id", UUID.class), ligne.getString("code"), ligne.getString("nom"),
                ligne.getObject("active_du", LocalDate.class),
                Optional.ofNullable(ligne.getObject("active_au", LocalDate.class)), ligne.getBoolean("est_active"),
                Optional.ofNullable(ligne.getObject("type_installation_id", UUID.class)));
    }

    public static UniteVue unite(ResultSet ligne) throws SQLException {
        return new UniteVue(ligne.getObject("id", UUID.class), ligne.getObject("installation_id", UUID.class),
                ligne.getString("code"), ligne.getString("nom"), Optional.ofNullable(ligne.getObject("clientele_id", UUID.class)));
    }

    /** Unité à modifier (ST-36 b : clientèle). */
    public static Unite uniteEntite(LocataireId locataire, ResultSet ligne) throws SQLException {
        return new Unite(new UniteId(ligne.getObject("id", UUID.class)), locataire, new InstallationId(ligne.getObject("installation_id",
                UUID.class)), new Description(new CodeStructure(ligne.getString("code")), new NomStructure(ligne.getString("nom"))),
                Optional.ofNullable(ligne.getObject("clientele_id", UUID.class)).map(ClienteleId::new));
    }
}
