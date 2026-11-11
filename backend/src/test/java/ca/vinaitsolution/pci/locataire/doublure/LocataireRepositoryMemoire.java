package ca.vinaitsolution.pci.locataire.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.domaine.entite.Locataire;
import ca.vinaitsolution.pci.locataire.domaine.exception.CodeLocataireDejaUtilise;
import ca.vinaitsolution.pci.locataire.domaine.port.LocataireRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Doublure du registre ; mêmes garanties que l'adaptateur JDBC (suite de contrat). */
public final class LocataireRepositoryMemoire implements LocataireRepository {

    private final Map<LocataireId, Locataire> locataires = new HashMap<>();

    @Override
    public void ajouter(Locataire locataire) {
        if (locataires.values().stream().anyMatch(existant -> existant.profil().code().equals(locataire.profil().code()))) {
            throw new CodeLocataireDejaUtilise();
        }
        locataires.put(locataire.id(), copie(locataire));
    }

    @Override
    public void mettreAJour(Locataire locataire) {
        locataires.replace(locataire.id(), copie(locataire));
    }

    @Override
    public Optional<Locataire> charger(LocataireId id) {
        return Optional.ofNullable(locataires.get(id)).map(LocataireRepositoryMemoire::copie);
    }

    private static Locataire copie(Locataire locataire) {
        return new Locataire(locataire.id(), locataire.profil(), locataire.administrateurInitial(), locataire.suspension());
    }
}
