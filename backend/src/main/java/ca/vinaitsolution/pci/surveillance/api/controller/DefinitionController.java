package ca.vinaitsolution.pci.surveillance.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.surveillance.api.dto.DefinitionReponse;
import ca.vinaitsolution.pci.surveillance.api.dto.IdentifiantDefinitionReponse;
import ca.vinaitsolution.pci.surveillance.api.dto.NouvelleDefinitionDemande;
import ca.vinaitsolution.pci.surveillance.api.mappeur.SurveillanceMappeur;
import ca.vinaitsolution.pci.surveillance.application.commande.CreerDefinitionCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.CreerDefinitionGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.requete.ListerDefinitionsRequete;
import ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire.ListerDefinitionsGestionnaire;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DefinitionId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Définitions de surveillance du tenant (ST-03) : liste bornée avec leurs versions, création. */
@RestController
@RequestMapping("/api/v1/surveillance/definitions")
public class DefinitionController {

    private final ContexteLocataire contexte;
    private final ListerDefinitionsGestionnaire liste;
    private final CreerDefinitionGestionnaire creation;

    public DefinitionController(ContexteLocataire contexte, ListerDefinitionsGestionnaire liste,
                                CreerDefinitionGestionnaire creation) {
        this.contexte = contexte;
        this.liste = liste;
        this.creation = creation;
    }

    @GetMapping
    public List<DefinitionReponse> lister() {
        return liste.traiter(new ListerDefinitionsRequete(contexte.locataireId())).stream().map(SurveillanceMappeur::definition)
                .toList();
    }

    @PostMapping
    public ResponseEntity<IdentifiantDefinitionReponse> creer(@RequestBody NouvelleDefinitionDemande demande) {
        DefinitionId cree = creation.traiter(new CreerDefinitionCommande(contexte.locataireId(), demande.code(),
                Objects.requireNonNullElse(demande.libelles(), Map.of()), Optional.ofNullable(demande.programmeId())));
        return ResponseEntity.created(URI.create("/api/v1/surveillance/definitions/" + cree.valeur()))
                .body(new IdentifiantDefinitionReponse(cree.valeur()));
    }
}
