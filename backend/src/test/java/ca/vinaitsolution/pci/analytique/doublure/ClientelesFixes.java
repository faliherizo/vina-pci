package ca.vinaitsolution.pci.analytique.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.port.Clienteles;
import ca.vinaitsolution.pci.organisation.application.vue.ClienteleVue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Clientèles du catalogue désigné, fixées par le test pour chaque tenant (ST-36 b) ; même contrat que l'adaptateur de l'organisation. */
public final class ClientelesFixes implements Clienteles {

    private final Map<LocataireId, List<ClienteleVue>> parTenant = new HashMap<>();

    public void clientele(LocataireId locataire, ClienteleVue clientele) {
        parTenant.computeIfAbsent(locataire, cle -> new ArrayList<>()).add(clientele);
    }

    @Override
    public List<ClienteleVue> clienteles(LocataireId locataire) {
        return List.copyOf(parTenant.getOrDefault(locataire, List.of()));
    }
}
