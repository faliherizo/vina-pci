package ca.vinaitsolution.pci.retention.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.retention.domaine.entite.DureesRetention;
import ca.vinaitsolution.pci.retention.domaine.port.DureesRetentionRepository;

import java.util.HashMap;
import java.util.Map;

/** Politiques en mémoire, même contrat que l'adaptateur JPA. */
public final class DureesRetentionMemoire implements DureesRetentionRepository {

    private final Map<LocataireId, DureesRetention> parTenant = new HashMap<>();

    @Override
    public DureesRetention charger(LocataireId locataire) {
        return parTenant.getOrDefault(locataire, DureesRetention.aucune(locataire));
    }

    @Override
    public void enregistrer(DureesRetention politique) {
        parTenant.put(politique.locataire(), politique);
    }
}
