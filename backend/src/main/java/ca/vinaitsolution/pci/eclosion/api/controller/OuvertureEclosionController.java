package ca.vinaitsolution.pci.eclosion.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.eclosion.api.dto.EclosionDemande;
import ca.vinaitsolution.pci.eclosion.api.dto.IdentifiantEclosionReponse;
import ca.vinaitsolution.pci.eclosion.api.mappeur.EclosionMappeur;
import ca.vinaitsolution.pci.eclosion.application.commande.OuvrirEclosionCommande;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.OuvrirEclosionGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.vue.SaisieEclosionVue;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.EclosionId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.Optional;

/** Ouverture d'une éclosion (ST-06, règles 1 et 4) : 400 champs, 409 numéro déjà utilisé. */
@RestController
public class OuvertureEclosionController {

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final OuvrirEclosionGestionnaire ouverture;

    public OuvertureEclosionController(ContexteLocataire contexte, ContexteUtilisateur utilisateur,
                                       OuvrirEclosionGestionnaire ouverture) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.ouverture = ouverture;
    }

    @PostMapping(EclosionController.CHEMIN)
    public ResponseEntity<IdentifiantEclosionReponse> ouvrir(@RequestBody EclosionDemande demande) {
        EclosionId creee = ouverture.traiter(new OuvrirEclosionCommande(contexte.locataireId(), new SaisieEclosionVue(
                Optional.ofNullable(demande.numero()), Optional.ofNullable(demande.categorieId()),
                Optional.ofNullable(demande.agentId()), Optional.ofNullable(demande.debut())),
                EclosionMappeur.perimetre(demande.lieux(), demande.mesures()), utilisateur.acteur()));
        return ResponseEntity.created(URI.create(EclosionController.CHEMIN + "/" + creee.valeur())).body(new IdentifiantEclosionReponse(creee.valeur()));
    }
}
