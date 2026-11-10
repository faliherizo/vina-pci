package ca.vinaitsolution.pci.organisation.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.domaine.entite.Installation;
import ca.vinaitsolution.pci.organisation.domaine.valeur.CodeStructure;
import ca.vinaitsolution.pci.organisation.domaine.valeur.Description;
import ca.vinaitsolution.pci.organisation.domaine.valeur.InstallationId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.NomStructure;
import ca.vinaitsolution.pci.organisation.domaine.valeur.PeriodeActivite;

import java.time.LocalDate;
import java.util.UUID;

/** Données de test du module organisation. */
public final class OrganisationFabrique {

    public static final LocalDate OUVERTURE = LocalDate.parse("2020-01-01");

    private OrganisationFabrique() {
    }

    public static Installation installation(LocataireId locataire, String code) {
        return new Installation(new InstallationId(UUID.randomUUID()), locataire,
                new Description(new CodeStructure(code), new NomStructure("Hôpital " + code)),
                PeriodeActivite.ouverteLe(OUVERTURE));
    }

    public static Description description(String code) {
        return new Description(new CodeStructure(code), new NomStructure("Unité " + code));
    }
}
