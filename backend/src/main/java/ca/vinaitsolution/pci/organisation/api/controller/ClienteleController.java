package ca.vinaitsolution.pci.organisation.api.controller;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.organisation.api.dto.ClienteleReponse;
import ca.vinaitsolution.pci.organisation.api.mappeur.OrganisationMappeur;
import ca.vinaitsolution.pci.organisation.application.requete.ListerClientelesRequete;
import ca.vinaitsolution.pci.organisation.application.requete.gestionnaire.ListerClientelesGestionnaire;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Clientèles proposées à l'attribution d'une unité (ST-36 b, C-68). */
@RestController
public class ClienteleController {

    private final ContexteLocataire contexte;
    private final ListerClientelesGestionnaire liste;

    public ClienteleController(ContexteLocataire contexte, ListerClientelesGestionnaire liste) {
        this.contexte = contexte;
        this.liste = liste;
    }

    @GetMapping("/api/v1/installations/clienteles")
    @ReferentielBorne
    public List<ClienteleReponse> lister() {
        return liste.traiter(new ListerClientelesRequete(contexte.locataireId())).stream().map(OrganisationMappeur::clientele).toList();
    }
}
