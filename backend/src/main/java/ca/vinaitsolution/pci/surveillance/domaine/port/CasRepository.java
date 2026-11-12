package ca.vinaitsolution.pci.surveillance.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.domaine.entite.CasCandidat;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DefinitionId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ResultatRef;

public interface CasRepository {

    void ajouter(CasCandidat cas);

    /** Un cas existe-t-il déjà pour ce résultat et cette définition (règle 9 : au plus un) ? */
    boolean existe(LocataireId locataire, DefinitionId definition, ResultatRef resultat);
}
