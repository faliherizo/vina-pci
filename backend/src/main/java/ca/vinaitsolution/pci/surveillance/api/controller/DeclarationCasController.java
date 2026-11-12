package ca.vinaitsolution.pci.surveillance.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.surveillance.api.dto.IdentifiantCasReponse;
import ca.vinaitsolution.pci.surveillance.api.dto.SaisieCasDemande;
import ca.vinaitsolution.pci.surveillance.api.mappeur.CasMappeur;
import ca.vinaitsolution.pci.surveillance.application.commande.CorrigerCasCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.DeclarerCasCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.CorrigerCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.DeclarerCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.Optional;
import java.util.UUID;

/** Déclaration manuelle d'un cas et sa correction avant décision (ST-02, CA-5, CA-6 ; EF-014). */
@RestController
public class DeclarationCasController {

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final DeclarerCasGestionnaire declaration;
    private final CorrigerCasGestionnaire correction;

    public DeclarationCasController(ContexteLocataire contexte, ContexteUtilisateur utilisateur,
                                    DeclarerCasGestionnaire declaration, CorrigerCasGestionnaire correction) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.declaration = declaration;
        this.correction = correction;
    }

    @PostMapping(CasController.CHEMIN)
    public ResponseEntity<IdentifiantCasReponse> declarer(@RequestBody SaisieCasDemande demande) {
        CasId cree = declaration.traiter(new DeclarerCasCommande(contexte.locataireId(), Optional.ofNullable(demande.patientId()),
                CasMappeur.saisie(demande), utilisateur.acteur()));
        return ResponseEntity.created(URI.create(CasController.CHEMIN + "/" + cree.valeur()))
                .body(new IdentifiantCasReponse(cree.valeur()));
    }

    @PostMapping(CasController.CHEMIN + "/{id}/correction")
    public ResponseEntity<Void> corriger(@PathVariable UUID id, @RequestBody SaisieCasDemande demande) {
        correction.traiter(new CorrigerCasCommande(contexte.locataireId(), id, CasMappeur.version(demande.version()),
                CasMappeur.saisie(demande)));
        return ResponseEntity.noContent().build();
    }
}
