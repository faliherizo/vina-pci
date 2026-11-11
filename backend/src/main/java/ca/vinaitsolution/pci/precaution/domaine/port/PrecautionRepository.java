package ca.vinaitsolution.pci.precaution.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.precaution.domaine.entite.Precaution;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PrecautionId;

import java.util.Optional;

public interface PrecautionRepository {

    void ajouter(Precaution precaution);

    void mettreAJour(Precaution precaution);

    Optional<Precaution> charger(LocataireId locataire, PrecautionId id);
}
