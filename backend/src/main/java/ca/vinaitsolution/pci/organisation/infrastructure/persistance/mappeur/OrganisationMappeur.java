package ca.vinaitsolution.pci.organisation.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.organisation.application.vue.UniteVue;
import ca.vinaitsolution.pci.organisation.domaine.entite.Installation;
import ca.vinaitsolution.pci.organisation.domaine.entite.Unite;
import ca.vinaitsolution.pci.organisation.domaine.valeur.ClienteleId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.CodeStructure;
import ca.vinaitsolution.pci.organisation.domaine.valeur.Description;
import ca.vinaitsolution.pci.organisation.domaine.valeur.InstallationId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.NomStructure;
import ca.vinaitsolution.pci.organisation.domaine.valeur.PeriodeActivite;
import ca.vinaitsolution.pci.organisation.domaine.valeur.TypeInstallationId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.UniteId;
import ca.vinaitsolution.pci.organisation.infrastructure.persistance.jpa.InstallationJpa;
import ca.vinaitsolution.pci.organisation.infrastructure.persistance.jpa.UniteJpa;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/** Agrégats et vues ↔ entités JPA du module organisation ; « active » s'évalue par le domaine, au jour donné. */
public final class OrganisationMappeur {

    private OrganisationMappeur() {
    }

    public static InstallationJpa jpa(Installation installation) {
        return new InstallationJpa(new InstallationJpa.Cle(installation.locataire().valeur(), installation.id().valeur()),
                description(installation.description(), installation.type().map(TypeInstallationId::valeur).orElse(null)),
                installation.periode().activeDu(), installation.periode().activeAu().orElse(null));
    }

    public static UniteJpa jpa(Unite unite) {
        return new UniteJpa(new InstallationJpa.Cle(unite.locataire().valeur(), unite.id().valeur()), unite.installation().valeur(),
                description(unite.description(), null));
    }

    private static InstallationJpa.Description description(Description description, UUID type) {
        return new InstallationJpa.Description(description.code().valeur(), description.nom().valeur(), type);
    }

    public static Installation installation(InstallationJpa ligne) {
        Installation installation = new Installation(new InstallationId(ligne.id()), new LocataireId(ligne.locataireId()),
                description(ligne.code(), ligne.nom()), periode(ligne));
        Optional.ofNullable(ligne.typeInstallationId()).map(TypeInstallationId::new).ifPresent(installation::classer);
        return installation;
    }

    public static InstallationVue vue(InstallationJpa ligne, LocalDate jour) {
        return new InstallationVue(ligne.id(), ligne.code(), ligne.nom(), ligne.activeDu(), Optional.ofNullable(ligne.activeAu()),
                periode(ligne).estActiveLe(jour), Optional.ofNullable(ligne.typeInstallationId()));
    }

    public static UniteVue vue(UniteJpa ligne) {
        return new UniteVue(ligne.id(), ligne.installationId(), ligne.code(), ligne.nom(), Optional.ofNullable(ligne.clienteleId()));
    }

    /** Unité à modifier (ST-36 b : clientèle). */
    public static Unite unite(LocataireId locataire, UniteJpa ligne) {
        return new Unite(new UniteId(ligne.id()), locataire, new InstallationId(ligne.installationId()),
                description(ligne.code(), ligne.nom()), Optional.ofNullable(ligne.clienteleId()).map(ClienteleId::new));
    }

    private static Description description(String code, String nom) {
        return new Description(new CodeStructure(code), new NomStructure(nom));
    }

    private static PeriodeActivite periode(InstallationJpa ligne) {
        return new PeriodeActivite(ligne.activeDu(), Optional.ofNullable(ligne.activeAu()));
    }
}
