package ca.vinaitsolution.pci.locataire.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.domaine.entite.DemandeDestruction;

import java.util.Optional;

/** Demandes et attestations de destruction (registre de la plateforme, portée plateforme). */
public interface DestructionRepository {

    Optional<DemandeDestruction> charger(LocataireId locataire);

    void ajouter(DemandeDestruction demande);

    void attester(DemandeDestruction demande);
}
