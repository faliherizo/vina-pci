package ca.vinaitsolution.pci.alerte.domaine.port;

import ca.vinaitsolution.pci.alerte.domaine.entite.Alerte;
import ca.vinaitsolution.pci.alerte.domaine.valeur.AlerteId;
import ca.vinaitsolution.pci.alerte.domaine.valeur.MouvementRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PortageId;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Optional;

public interface AlerteRepository {

    void ajouter(Alerte alerte);

    /** Une alerte existe-t-elle déjà pour ce portage et ce mouvement (message ADT rejoué) ? */
    boolean existe(LocataireId locataire, PortageId portage, MouvementRef mouvement);

    Optional<Alerte> charger(LocataireId locataire, AlerteId alerte);

    void mettreAJour(Alerte alerte);
}
