package ca.vinaitsolution.pci.eclosion.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.eclosion.api.dto.PerimetreDemande;
import ca.vinaitsolution.pci.eclosion.api.mappeur.EclosionMappeur;
import ca.vinaitsolution.pci.eclosion.application.commande.AjusterEclosionCommande;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.AjusterEclosionGestionnaire;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** Lieux et mesures d'une éclosion ouverte (ST-06, règle 5). */
@RestController
public class PerimetreEclosionController {

    private final ContexteLocataire contexte;
    private final AjusterEclosionGestionnaire ajustement;

    public PerimetreEclosionController(ContexteLocataire contexte, AjusterEclosionGestionnaire ajustement) {
        this.contexte = contexte;
        this.ajustement = ajustement;
    }

    @PostMapping(EclosionController.CHEMIN + "/{id}/perimetre")
    public ResponseEntity<Void> ajuster(@PathVariable UUID id, @RequestBody PerimetreDemande demande) {
        ajustement.traiter(new AjusterEclosionCommande(contexte.locataireId(), id,
                EclosionMappeur.perimetre(demande.lieux(), demande.mesures())));
        return ResponseEntity.noContent().build();
    }
}
