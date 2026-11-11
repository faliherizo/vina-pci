package ca.vinaitsolution.pci.laboratoire.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.laboratoire.domaine.entite.Resultat;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.OrigineResultat;

import java.util.Optional;

public interface ResultatRepository {

    void ajouter(Resultat resultat);

    void mettreAJour(Resultat resultat);

    Optional<Resultat> parOrigine(LocataireId locataire, OrigineResultat origine);
}
