package ca.vinaitsolution.pci.integration.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.integration.api.dto.EcouteurReponse;
import ca.vinaitsolution.pci.integration.api.mappeur.IntegrationMappeur;
import ca.vinaitsolution.pci.integration.application.requete.ListerEcouteursRequete;
import ca.vinaitsolution.pci.integration.application.requete.gestionnaire.ListerEcouteursGestionnaire;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Écouteurs MLLP des connecteurs du tenant du jeton (ST-15 règle 11), lecture seule. */
@RestController
public class EcouteurController {

    private final ContexteLocataire contexte;
    private final ListerEcouteursGestionnaire ecouteurs;

    public EcouteurController(ContexteLocataire contexte, ListerEcouteursGestionnaire ecouteurs) {
        this.contexte = contexte;
        this.ecouteurs = ecouteurs;
    }

    @GetMapping("/api/v1/integration/ecouteurs")
    public List<EcouteurReponse> lister() {
        return ecouteurs.traiter(new ListerEcouteursRequete(contexte.locataireId())).stream().map(IntegrationMappeur::ecouteur).toList();
    }
}
