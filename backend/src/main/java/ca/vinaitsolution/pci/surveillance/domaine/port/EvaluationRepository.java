package ca.vinaitsolution.pci.surveillance.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Evaluation;

public interface EvaluationRepository {

    void ajouter(LocataireId locataire, Evaluation evaluation);
}
