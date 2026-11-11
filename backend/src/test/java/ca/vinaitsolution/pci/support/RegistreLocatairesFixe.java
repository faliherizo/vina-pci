package ca.vinaitsolution.pci.support;

import ca.vinaitsolution.pci.commun.application.port.RegistreLocataires;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Set;

/** Doublure du registre des tenants : tenants actifs fixés, aucun administrateur initial. */
public record RegistreLocatairesFixe(Set<LocataireId> actifs) implements RegistreLocataires {

    @Override
    public boolean estActif(LocataireId locataire) {
        return actifs.contains(locataire);
    }

    @Override
    public boolean estAdministrateurInitial(LocataireId locataire, String sujet) {
        return false;
    }
}
