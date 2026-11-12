package ca.vinaitsolution.pci.exposition.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.domaine.entite.Exposition;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ExpositionId;

import java.util.Optional;

public interface ExpositionRepository {

    void ajouter(Exposition exposition);

    Optional<Exposition> charger(LocataireId locataire, ExpositionId exposition);

    void mettreAJour(Exposition exposition);
}
